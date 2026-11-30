package com.brainrush.live.game;

import com.brainrush.live.entity.*;import com.brainrush.live.repository.FootballPlayerRepository;import com.brainrush.live.service.FootballAnswerService;import com.fasterxml.jackson.databind.ObjectMapper;import org.springframework.stereotype.Component;
import java.util.*;import java.util.concurrent.ThreadLocalRandom;

@Component
public class FootballPlayerGameProvider implements GameModeProvider {
    private final FootballPlayerRepository players;private final FootballAnswerService answers;private final ObjectMapper json;
    public FootballPlayerGameProvider(FootballPlayerRepository players,FootballAnswerService answers,ObjectMapper json){this.players=players;this.answers=answers;this.json=json;}
    @Override public GameMode mode(){return GameMode.GUESS_THE_PLAYER;}
    @Override public GameQuestionData generate(Difficulty difficulty,Set<String> excluded){var eligible=players.findPhotoEligible().stream().filter(p->difficulty.name().equals(p.getDifficulty())).filter(p->!excluded.contains("player:"+p.getExternalId())).toList();if(eligible.isEmpty())eligible=players.findPhotoEligible().stream().filter(p->!excluded.contains("player:"+p.getExternalId())).toList();if(eligible.isEmpty())throw new IllegalStateException("No licensed football player photographs available");var player=eligible.get(ThreadLocalRandom.current().nextInt(eligible.size()));
        return new GameQuestionData(mode(),"PHOTO",Difficulty.valueOf(player.getDifficulty()),"WHO IS THIS?",player.getFullName(),answers.playerAnswers(player),player.getFullName()+" · "+safe(player.getNationality())+" · "+safe(player.getPosition()),"photo:"+player.getExternalId(),"player:"+player.getExternalId(),"{}",write(Map.of("kind","player-photo")),write(Map.of("kind","player-photo","player",player.getFullName(),"nationality",safe(player.getNationality()),"position",safe(player.getPosition()))),player.getPhotoAsset().getLocalPath(),"Wikimedia Commons",player.getSourceUrl());}
    @Override public boolean matches(String raw,Question q){return players.findByExternalId(q.getContentId().substring("player:".length())).map(p->answers.playerMatches(raw,p)).orElse(false);}
    @Override public long availableCount(){return players.findPhotoEligible().size();}
    private String write(Object value){try{return json.writeValueAsString(value);}catch(Exception ex){throw new IllegalStateException(ex);}}private String safe(String value){return value==null?"":value;}
}
