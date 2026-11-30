package com.brainrush.live.game;

import com.brainrush.live.entity.*;import com.brainrush.live.repository.*;import com.brainrush.live.service.FootballAnswerService;
import com.fasterxml.jackson.databind.ObjectMapper;import org.springframework.stereotype.Component;
import java.util.*;import java.util.concurrent.ThreadLocalRandom;

@Component
public class FootballCareerGameProvider implements GameModeProvider {
    private final FootballPlayerRepository players;private final CareerEntryRepository careers;private final FootballAnswerService answers;private final ObjectMapper json;
    public FootballCareerGameProvider(FootballPlayerRepository players,CareerEntryRepository careers,FootballAnswerService answers,ObjectMapper json){this.players=players;this.careers=careers;this.answers=answers;this.json=json;}
    @Override public GameMode mode(){return GameMode.GUESS_THE_CAREER;}
    @Override public GameQuestionData generate(Difficulty difficulty,Set<String> excluded){var eligible=players.findCareerEligible().stream().filter(p->difficulty.name().equals(p.getDifficulty())).filter(p->!excluded.contains("player:"+p.getExternalId())).toList();if(eligible.isEmpty())eligible=players.findCareerEligible().stream().filter(p->!excluded.contains("player:"+p.getExternalId())).toList();if(eligible.isEmpty())throw new IllegalStateException("No verified football careers available");
        var player=eligible.get(ThreadLocalRandom.current().nextInt(eligible.size()));var rows=careers.findByPlayerIdOrderBySequenceNumberAsc(player.getId());var career=rows.stream().map(this::row).toList();
        return new GameQuestionData(mode(),"FULL_CAREER",Difficulty.valueOf(player.getDifficulty()),"WHO AM I?",player.getFullName(),answers.playerAnswers(player),
                player.getFullName()+" · "+safe(player.getNationality())+" · "+safe(player.getPosition()),"career:"+player.getExternalId(),"player:"+player.getExternalId(),"{}",write(Map.of("kind","career","entries",career)),write(Map.of("kind","career","entries",career,"player",player.getFullName(),"nationality",safe(player.getNationality()),"position",safe(player.getPosition()))),null,"OpenFootballBase / Wikidata / Wikipedia",player.getSourceUrl());}
    @Override public boolean matches(String raw,Question q){return players.findByExternalId(q.getContentId().substring("player:".length())).map(p->answers.playerMatches(raw,p)).orElse(false);}
    @Override public long availableCount(){return players.findCareerEligible().size();}
    private Map<String,Object> row(CareerEntry e){var m=new LinkedHashMap<String,Object>();m.put("club",e.getClub().getShortName());m.put("officialClub",e.getClub().getOfficialName());m.put("startYear",e.getStartYear());m.put("endYear",e.getEndYear());m.put("loan",e.isLoan());m.put("crest",e.getClub().getCrestAsset()==null?null:e.getClub().getCrestAsset().getLocalPath());return m;}
    private String write(Object value){try{return json.writeValueAsString(value);}catch(Exception ex){throw new IllegalStateException(ex);}}private String safe(String value){return value==null?"":value;}
}
