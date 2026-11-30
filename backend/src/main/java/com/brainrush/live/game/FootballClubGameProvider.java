package com.brainrush.live.game;

import com.brainrush.live.entity.*;import com.brainrush.live.repository.FootballClubRepository;import com.brainrush.live.service.FootballAnswerService;import com.fasterxml.jackson.core.type.TypeReference;import com.fasterxml.jackson.databind.ObjectMapper;import org.springframework.stereotype.Component;
import java.util.*;import java.util.concurrent.ThreadLocalRandom;

@Component
public class FootballClubGameProvider implements GameModeProvider {
    private final FootballClubRepository clubs;private final FootballAnswerService answers;private final TextAnswerMatcher matcher;private final ObjectMapper json;
    public FootballClubGameProvider(FootballClubRepository clubs,FootballAnswerService answers,TextAnswerMatcher matcher,ObjectMapper json){this.clubs=clubs;this.answers=answers;this.matcher=matcher;this.json=json;}
    @Override public GameMode mode(){return GameMode.GUESS_THE_CLUB;}
    @Override public GameQuestionData generate(Difficulty difficulty,Set<String> excluded){var eligible=clubs.findByVerifiedTrueAndEnabledTrueAndCrestAssetIsNotNull().stream().filter(c->difficulty.name().equals(c.getDifficulty())).filter(c->!excluded.contains("club:"+c.getExternalId())).toList();if(eligible.isEmpty())eligible=clubs.findByVerifiedTrueAndEnabledTrueAndCrestAssetIsNotNull().stream().filter(c->!excluded.contains("club:"+c.getExternalId())).toList();if(eligible.isEmpty())throw new IllegalStateException("No licensed club crests available");var club=eligible.get(ThreadLocalRandom.current().nextInt(eligible.size()));
        return new GameQuestionData(mode(),safe(club.getLeague()),Difficulty.valueOf(club.getDifficulty()),"WHICH CLUB IS THIS?",club.getOfficialName(),answers.clubAnswers(club),club.getOfficialName()+" · "+safe(club.getCountry())+" · "+safe(club.getLeague()),"club:"+club.getExternalId(),"club:"+club.getExternalId(),"{}",write(Map.of("kind","club-crest")),write(Map.of("kind","club-crest","club",club.getOfficialName(),"country",safe(club.getCountry()),"league",safe(club.getLeague()))),club.getCrestAsset().getLocalPath(),"Wikimedia Commons",club.getSourceUrl());}
    @Override public boolean matches(String raw,Question q){return clubs.findByExternalId(q.getContentId().substring("club:".length())).map(c->matcher.matches(raw,answers.clubAnswers(c),true)).orElse(false);}
    @Override public long availableCount(){return clubs.findByVerifiedTrueAndEnabledTrueAndCrestAssetIsNotNull().size();}
    private String write(Object value){try{return json.writeValueAsString(value);}catch(Exception ex){throw new IllegalStateException(ex);}}private String safe(String value){return value==null?"":value;}
}
