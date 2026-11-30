package com.brainrush.live.game;

import com.brainrush.live.entity.*;
import com.brainrush.live.repository.CountryRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class FlagGameProvider implements GameModeProvider {
    private final CountryRepository countries;private final ObjectMapper json;private final TextAnswerMatcher matcher;
    public FlagGameProvider(CountryRepository countries,ObjectMapper json,TextAnswerMatcher matcher){this.countries=countries;this.json=json;this.matcher=matcher;}
    @Override public GameMode mode(){return GameMode.GUESS_THE_FLAG;}
    @Override public GameQuestionData generate(Difficulty difficulty,Set<String> excluded){
        var all=countries.findByActiveTrue();
        var candidates=all.stream().filter(c->difficulty.name().equals(c.getDifficulty())).filter(c->!excluded.contains("country:"+c.getIso2())).toList();
        if(candidates.isEmpty())candidates=all.stream().filter(c->!excluded.contains("country:"+c.getIso2())).toList();
        if(candidates.isEmpty())candidates=all;
        if(candidates.isEmpty())throw new IllegalStateException("No active country data available");
        var country=candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));var alternatives=answers(country);
        return new GameQuestionData(mode(),country.getContinent(),Difficulty.valueOf(country.getDifficulty()),"WHICH COUNTRY IS THIS?",country.getNameEn(),alternatives,
                country.getNameEn()+" — Capital: "+country.getCapital()+" · "+country.getContinent(),"flag:"+country.getIso2(),"country:"+country.getIso2(),"{}",
                write(Map.of("kind","flag","iso2",country.getIso2())),write(Map.of("kind","flag","iso2",country.getIso2(),"country",country.getNameEn(),"capital",country.getCapital(),"continent",country.getContinent())),
                country.getFlagAssetPath(),country.getSourceName(),country.getSourceUrl());
    }
    @Override public boolean matches(String raw,Question question){
        var accepted=new ArrayList<String>();accepted.add(question.getAnswer());accepted.addAll(read(question.getAlternativesJson()));
        if(!matcher.matches(raw,accepted,true))return false;
        String normalized=matcher.normalize(raw);int matches=0;
        for(var country:countries.findByActiveTrue()){
            boolean same=false;for(var answer:answers(country))if(normalized.equals(matcher.normalize(answer))){same=true;break;}
            if(same&&++matches>1)return false;
        }
        return true;
    }
    @Override public long availableCount(){return countries.countByActiveTrue();}
    private List<String> answers(Country country){var values=new LinkedHashSet<String>();values.add(country.getNameEn());values.add(country.getNameIt());values.addAll(read(country.getAlternativeNamesJson()));return List.copyOf(values);}
    private List<String> read(String value){try{return json.readValue(value,new TypeReference<List<String>>(){});}catch(Exception ex){return List.of();}}
    private String write(Object value){try{return json.writeValueAsString(value);}catch(Exception ex){throw new IllegalStateException(ex);}}
}
