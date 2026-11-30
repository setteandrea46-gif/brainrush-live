package com.brainrush.live.service;

import com.brainrush.live.entity.*;
import com.brainrush.live.game.TextAnswerMatcher;
import com.brainrush.live.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class FootballAnswerService {
    private final FootballPlayerRepository players;private final ObjectMapper json;private final TextAnswerMatcher matcher;
    public FootballAnswerService(FootballPlayerRepository players,ObjectMapper json,TextAnswerMatcher matcher){this.players=players;this.json=json;this.matcher=matcher;}
    public List<String> playerAnswers(FootballPlayer player){var values=new LinkedHashSet<String>();values.add(player.getFullName());values.add(player.getDisplayName());values.addAll(read(player.getNicknamesJson()));values.addAll(read(player.getAlternativeAnswersJson()));
        if(player.getSurname()!=null&&!player.getSurname().isBlank()&&surnameUnique(player.getSurname()))values.add(player.getSurname());return List.copyOf(values);}
    public boolean playerMatches(String raw,FootballPlayer player){return matcher.matches(raw,playerAnswers(player),true);}
    public List<String> clubAnswers(FootballClub club){var values=new LinkedHashSet<String>();values.add(club.getOfficialName());values.add(club.getShortName());values.addAll(read(club.getAlternativeNamesJson()));return List.copyOf(values);}
    private boolean surnameUnique(String surname){String normalized=matcher.normalize(surname);return players.findCareerEligible().stream().filter(p->p.getSurname()!=null&&matcher.normalize(p.getSurname()).equals(normalized)).limit(2).count()==1;}
    private List<String> read(String value){try{return json.readValue(value,new TypeReference<List<String>>(){});}catch(Exception ex){return List.of();}}
}
