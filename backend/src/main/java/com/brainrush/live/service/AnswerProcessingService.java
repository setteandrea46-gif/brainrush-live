package com.brainrush.live.service;

import com.brainrush.live.dto.*;
import com.brainrush.live.entity.*;
import com.brainrush.live.game.*;
import com.brainrush.live.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AnswerProcessingService {
    private final GameEngineService engine;private final AnswerNormalizer normalizer;private final GameModeRegistry providers;private final TextAnswerMatcher textMatcher;private final PlayerRepository players;
    private final PlayerAnswerRepository answers;private final PlayerStatisticsRepository statistics;private final ProcessedChatMessageRepository processed;
    private final ScoringService scoring;private final Map<String,RateWindow> rateLimits=new ConcurrentHashMap<>();
    public AnswerProcessingService(GameEngineService engine,AnswerNormalizer normalizer,GameModeRegistry providers,TextAnswerMatcher textMatcher,PlayerRepository players,PlayerAnswerRepository answers,PlayerStatisticsRepository statistics,ProcessedChatMessageRepository processed,ScoringService scoring){this.engine=engine;this.normalizer=normalizer;this.providers=providers;this.textMatcher=textMatcher;this.players=players;this.answers=answers;this.statistics=statistics;this.processed=processed;this.scoring=scoring;}

    @Transactional
    public AnswerResult process(ChatMessage message){
        if(message==null||message.messageId()==null||message.publishedAt()==null)return AnswerResult.rejected("INVALID_MESSAGE");
        if(processed.existsById(message.messageId())||answers.existsByMessageId(message.messageId()))return AnswerResult.rejected("DUPLICATE_MESSAGE");
        processed.save(new ProcessedChatMessage(message.messageId(),message.source(),Instant.now()));
        if(!engine.source().equals(message.source()))return AnswerResult.rejected("SOURCE_ISOLATED");
        if(!allow(message.authorChannelId(),message.publishedAt()))return AnswerResult.rejected("RATE_LIMITED");
        var round=engine.activeRound().orElse(null);if(round==null||!engine.answersOpenAt(message.publishedAt()))return AnswerResult.rejected("OUTSIDE_WINDOW");
        String normalized;
        if(round.getGameMode()==GameMode.MATH_CHALLENGE){var parsed=normalizer.normalize(message.text(),false);if(parsed.isEmpty())return AnswerResult.rejected("NOT_AN_ANSWER");normalized=parsed.get().stripTrailingZeros().toPlainString();}
        else{normalized=textMatcher.normalize(message.text());if(normalized.isBlank()||normalized.length()>80||normalized.split(" ").length>7)return AnswerResult.rejected("NOT_AN_ANSWER");}
        var player=players.findByExternalIdAndSource(message.authorChannelId(),message.source()).orElseGet(()->players.save(new Player(message.authorChannelId(),sanitize(message.displayName()),message.source(),Instant.now())));
        if(player.isBanned())return AnswerResult.rejected("PLAYER_BANNED");
        player.seenAs(sanitize(message.displayName()),Instant.now());players.save(player);
        if(answers.existsByRoundIdAndPlayerIdAndCorrectTrue(round.getId(),player.getId()))return AnswerResult.rejected("ALREADY_CORRECT");
        boolean correct=providers.provider(round.getGameMode()).matches(message.text(),round.getQuestion());
        long elapsed=Math.max(0,Duration.between(round.getAnswerOpenedAt(),message.publishedAt()).toMillis());
        var stat=statistics.findByPlayerId(player.getId()).orElseGet(()->new PlayerStatistics(player));
        int rank=correct?(int)answers.findByRoundIdOrderByReceivedAtAsc(round.getId()).stream().filter(PlayerAnswer::isCorrect).count()+1:0;
        int xp=correct?scoring.points(rank,stat.getCurrentStreak()+1,round.getSpecialEvent(),round.getQuestion().getDifficulty()):0;
        var answer=new PlayerAnswer(round,player,message.messageId(),message.text(),normalized,correct,message.publishedAt(),elapsed);answer.award(xp);
        try{answers.save(answer);}catch(DataIntegrityViolationException ex){return AnswerResult.rejected("DUPLICATE_CONCURRENT");}
        stat.record(correct,elapsed,xp,correct&&rank==1,Instant.now());statistics.save(stat);engine.publish();
        return new AnswerResult(true,correct,xp,correct?"CORRECT":"WRONG");
    }

    private boolean allow(String id,Instant now){RateWindow next=rateLimits.compute(id,(k,v)->v==null||Duration.between(v.start,now).toSeconds()>=10?new RateWindow(now,1):new RateWindow(v.start,v.count+1));return next.count<=8;}
    private String sanitize(String text){if(text==null||text.isBlank())return "Player";return text.replaceAll("[<>\\p{Cntrl}]","").strip().substring(0,Math.min(50,text.replaceAll("[<>\\p{Cntrl}]","").strip().length()));}
    private record RateWindow(Instant start,int count){}
}
