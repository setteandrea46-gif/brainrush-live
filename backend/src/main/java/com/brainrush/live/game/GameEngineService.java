package com.brainrush.live.game;

import com.brainrush.live.config.BrainRushProperties;
import com.brainrush.live.dto.*;
import com.brainrush.live.entity.*;
import com.brainrush.live.repository.*;
import com.brainrush.live.service.LeaderboardService;
import com.brainrush.live.service.GameRotationService;
import com.brainrush.live.service.GameConfigurationService;
import com.brainrush.live.service.RuntimeSettingsService;
import com.brainrush.live.streamerbot.StreamerBotChatProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class GameEngineService {
    private static final Logger log=LoggerFactory.getLogger(GameEngineService.class);
    private final BrainRushProperties properties;
    private final GameModeRegistry providers;
    private final GameRotationService rotation;
    private final GameConfigurationService configurations;
    private final GameSessionRepository sessions;
    private final QuestionRepository questionRepository;
    private final GameRoundRepository rounds;
    private final PlayerAnswerRepository answers;
    private final ContentUsageHistoryRepository usageHistory;
    private final LeaderboardService leaderboardService;
    private final SimpMessagingTemplate messaging;
    private final StreamerBotChatProvider streamerBot;
    private final ObjectMapper json;
    private final TransactionTemplate transactions;
    private final RuntimeSettingsService runtimeSettings;
    private final ReentrantLock lock=new ReentrantLock();
    private final AtomicLong version=new AtomicLong();
    private volatile RuntimeState runtime;
    private volatile GameSnapshot snapshot;
    private GameState stateBeforePause=GameState.WAITING;

    public GameEngineService(BrainRushProperties properties,GameModeRegistry providers,GameRotationService rotation,GameConfigurationService configurations,GameSessionRepository sessions,
                             QuestionRepository questionRepository,GameRoundRepository rounds,PlayerAnswerRepository answers,ContentUsageHistoryRepository usageHistory,
                             LeaderboardService leaderboardService,SimpMessagingTemplate messaging,StreamerBotChatProvider streamerBot,ObjectMapper json,PlatformTransactionManager transactionManager,RuntimeSettingsService runtimeSettings){
        this.properties=properties;this.providers=providers;this.rotation=rotation;this.configurations=configurations;this.sessions=sessions;this.questionRepository=questionRepository;
        this.rounds=rounds;this.answers=answers;this.usageHistory=usageHistory;this.leaderboardService=leaderboardService;this.messaging=messaging;this.streamerBot=streamerBot;this.json=json;this.transactions=new TransactionTemplate(transactionManager);this.runtimeSettings=runtimeSettings;
        snapshot=GameSnapshot.waiting(isDemo());
        streamerBot.onStatusChange(this::publish);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void autoStart(){ restoreOrWait(); }

    @Transactional
    public void restoreOrWait(){
        sessions.findFirstByStatusInOrderByStartedAtDesc(List.of("RUNNING","PAUSED")).ifPresentOrElse(session->{
            session.end(Instant.now());sessions.save(session);
            log.warn("Closed incomplete session {} during safe startup recovery",session.getPublicId());
        },()->{});
        publish();
    }

    @Transactional
    public GameSnapshot start(){
        lock.lock();
        try{
            if(runtime!=null && !"ENDED".equals(runtime.session.getStatus())) return snapshot;
            var now=Instant.now();var session=sessions.save(new GameSession(isDemo()?"DEMO":"LIVE",now));
            runtime=new RuntimeState(session,null,GameState.NEXT_ROUND,now,now,null);
            nextRound(now);return publish();
        }finally{lock.unlock();}
    }
    @Transactional public GameSnapshot play(GameMode mode,boolean abortCurrent){
        lock.lock();try{configurations.select(mode);if(runtime!=null){if(runtime.round!=null)runtime.round.end(Instant.now());runtime.session.end(Instant.now());sessions.save(runtime.session);runtime=null;}return start();}finally{lock.unlock();}
    }

    @Transactional
    public GameSnapshot pause(){
        lock.lock();try{if(runtime==null||runtime.state==GameState.PAUSED)return snapshot;stateBeforePause=runtime.state;runtime.pausedRemaining=runtime.phaseEnds==null?0:Math.max(0,Duration.between(Instant.now(),runtime.phaseEnds).toMillis());runtime.session.pause();runtime.state=GameState.PAUSED;runtime.phaseStarted=Instant.now();runtime.phaseEnds=null;sessions.save(runtime.session);return publish();}finally{lock.unlock();}
    }
    @Transactional
    public GameSnapshot resume(){
        lock.lock();try{if(runtime==null||runtime.state!=GameState.PAUSED)return snapshot;runtime.session.resume();runtime.state=stateBeforePause==GameState.PAUSED?GameState.QUESTION:stateBeforePause;runtime.phaseStarted=Instant.now();runtime.phaseEnds=runtime.phaseStarted.plusMillis(Math.max(250,runtime.pausedRemaining));sessions.save(runtime.session);return publish();}finally{lock.unlock();}
    }
    @Transactional
    public GameSnapshot stop(){
        lock.lock();try{if(runtime!=null){runtime.session.end(Instant.now());sessions.save(runtime.session);runtime=null;}snapshot=GameSnapshot.waiting(isDemo());return publish();}finally{lock.unlock();}
    }
    @Transactional public GameSnapshot skip(){lock.lock();try{if(runtime!=null)nextRound(Instant.now());return publish();}finally{lock.unlock();}}
    @Transactional public GameSnapshot reveal(){lock.lock();try{if(runtime!=null&&runtime.round!=null)transition(GameState.REVEAL,Instant.now());return publish();}finally{lock.unlock();}}
    @Transactional public GameSnapshot extraTime(){lock.lock();try{if(runtime!=null&&runtime.phaseEnds!=null&&(runtime.state==GameState.COUNTDOWN||runtime.state==GameState.GRACE_PERIOD)){runtime.phaseEnds=runtime.phaseEnds.plusSeconds(10);runtime.round.extendAnswers(10);rounds.save(runtime.round);}return publish();}finally{lock.unlock();}}
    @Transactional public GameSnapshot doublePoints(){lock.lock();try{if(runtime!=null&&runtime.round!=null){runtime.round.specialEvent(SpecialEvent.GOLDEN);rounds.save(runtime.round);}return publish();}finally{lock.unlock();}}

    @Scheduled(fixedDelay=250)
    public void tick(){
        if(runtime==null||runtime.state==GameState.PAUSED||runtime.phaseEnds==null||Instant.now().isBefore(runtime.phaseEnds))return;
        if(!lock.tryLock())return;
        try{transactions.executeWithoutResult(status->{var now=Instant.now();advance(now);publish();});}catch(Exception ex){log.error("Game engine tick failed",ex);}finally{lock.unlock();}
    }

    private void advance(Instant now){
        switch(runtime.state){
            case QUESTION -> transition(GameState.COUNTDOWN,now);
            case COUNTDOWN -> transition(GameState.GRACE_PERIOD,now);
            case GRACE_PERIOD -> transition(GameState.REVEAL,now);
            case REVEAL -> transition(GameState.WINNER,now);
            case WINNER -> transition(GameState.LEADERBOARD,now);
            case LEADERBOARD -> transition(GameState.NEXT_ROUND,now);
            case NEXT_ROUND -> nextRound(now);
            default -> { }
        }
    }

    private void transition(GameState next,Instant now){
        runtime.state=next;runtime.phaseStarted=now;runtime.phaseEnds=now.plusSeconds(duration(next));
        runtime.round.transition(next);if(next==GameState.NEXT_ROUND)runtime.round.end(now);rounds.save(runtime.round);
        if(next==GameState.WINNER)runtime.winner=findWinner();
    }

    private void nextRound(Instant now){
        int number=runtime.session.nextRound();sessions.save(runtime.session);
        var difficulty=runtimeSettings.current().getDifficulty();
        var event=SpecialEvent.NONE;
        var mode=configurations.selectedMode();var excluded=new HashSet<>(usageHistory.recentContentIds(configurations.current().minimumRepeatGap()));
        GameQuestionData generated;
        try{generated=providers.provider(mode).generate(difficulty,excluded);}catch(Exception ex){
            log.error("Provider {} failed, falling back to Math Challenge: {}",mode,ex.getMessage());mode=GameMode.MATH_CHALLENGE;generated=providers.provider(mode).generate(difficulty,excluded);
        }
        var question=questionRepository.save(new Question(generated,write(generated.alternatives()),now));
        var round=rounds.save(new GameRound(runtime.session,question,number,event,now));
        usageHistory.save(new ContentUsageHistory(mode,generated.contentId(),round,now));
        runtime=new RuntimeState(runtime.session,round,GameState.QUESTION,now,now.plusSeconds(duration(GameState.QUESTION)),null);
        var open=runtime.phaseEnds;var close=open.plusSeconds(runtimeSettings.current().getCountdownSeconds()+runtimeSettings.current().getGraceSeconds());
        round.openAnswers(open,close);rounds.save(round);
    }

    private SpecialEvent eventFor(int round){if(round%25==0)return SpecialEvent.BOSS;if(round%properties.game().goldenEveryRounds()==0)return SpecialEvent.GOLDEN;if(round%properties.game().expertEveryRounds()==0)return SpecialEvent.EXPERT;return SpecialEvent.NONE;}
    private long duration(GameState state){var s=runtimeSettings.current();return switch(state){case QUESTION->properties.game().questionIntroSeconds();case COUNTDOWN->s.getCountdownSeconds();case GRACE_PERIOD->s.getGraceSeconds();case REVEAL->s.getRevealSeconds();case WINNER->properties.game().winnerSeconds();case LEADERBOARD->properties.game().leaderboardSeconds();case NEXT_ROUND->properties.game().nextRoundSeconds();default->86400;};}
    private LeaderboardEntry findWinner(){
        return answers.findByRoundIdOrderByReceivedAtAsc(runtime.round.getId()).stream().filter(PlayerAnswer::isCorrect).findFirst()
                .flatMap(a->leaderboardService.overall(source()).stream().filter(e->e.playerId()==a.getPlayer().getId()).findFirst()).orElse(null);
    }

    public GameSnapshot current(){return snapshot;}
    public String currentAnswer(){return runtime==null||runtime.round==null?null:runtime.round.getQuestion().getAnswer();}
    public Optional<GameRound> activeRound(){return Optional.ofNullable(runtime).map(r->r.round);}
    public boolean answersOpenAt(Instant at){return runtime!=null&&runtime.round!=null&&(runtime.state==GameState.COUNTDOWN||runtime.state==GameState.GRACE_PERIOD)&&!at.isBefore(runtime.round.getAnswerOpenedAt())&&!at.isAfter(runtime.round.getAnswerClosesAt());}
    public String source(){return isDemo()?"DEMO":"YOUTUBE";}
    public boolean isDemo(){return "DEMO".equalsIgnoreCase(properties.mode());}

    public GameSnapshot publish(){
        var now=Instant.now();
        if(runtime==null){snapshot=new GameSnapshot(version.incrementAndGet(),"",GameState.WAITING,0,GameMode.MATH_CHALLENGE,"","","",null,null,null,"{}",now,now,null,SpecialEvent.NONE,isDemo(),isDemo()||"CONNECTED".equals(connectionStatus()),connectionStatus(),0,null,List.of(),OverlaySettings.defaults());}
        else{
            var q=runtime.round==null?null:runtime.round.getQuestion();
            boolean reveal=runtime.state==GameState.REVEAL||runtime.state==GameState.WINNER||runtime.state==GameState.LEADERBOARD||runtime.state==GameState.NEXT_ROUND;
            var board=leaderboardService.overall(source()).stream().limit(runtimeSettings.current().getLeaderboardSize()).toList();
            snapshot=new GameSnapshot(version.incrementAndGet(),runtime.session.getPublicId(),runtime.state,runtime.session.getCurrentRoundNumber(),q==null?GameMode.MATH_CHALLENGE:q.getGameMode(),q==null?"":q.getPrompt(),q==null?"":q.getCategory(),q==null?"":q.getDifficulty(),reveal&&q!=null?q.getAnswer():null,reveal&&q!=null?q.getExplanation():null,q==null?null:q.getAssetPath(),q==null?"{}":reveal?q.getRevealPayloadJson():q.getPublicPayloadJson(),now,runtime.phaseStarted,runtime.phaseEnds,runtime.round==null?SpecialEvent.NONE:runtime.round.getSpecialEvent(),isDemo(),isDemo()||"CONNECTED".equals(connectionStatus()),connectionStatus(),runtime.round==null?0:answers.countByRoundId(runtime.round.getId()),runtime.winner,board,OverlaySettings.defaults());
        }
        messaging.convertAndSend("/topic/game",snapshot);return snapshot;
    }
    private String connectionStatus(){return isDemo()?"MOCK_CONNECTED":streamerBot.status();}
    private String write(Object value){try{return json.writeValueAsString(value);}catch(Exception ex){throw new IllegalStateException(ex);}}
    private static final class RuntimeState{
        final GameSession session;final GameRound round;GameState state;Instant phaseStarted;Instant phaseEnds;LeaderboardEntry winner;long pausedRemaining;
        RuntimeState(GameSession s,GameRound r,GameState state,Instant started,Instant ends,LeaderboardEntry winner){this.session=s;this.round=r;this.state=state;this.phaseStarted=started;this.phaseEnds=ends;this.winner=winner;}
    }
}
