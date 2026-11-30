package com.brainrush.live.config;

import com.brainrush.live.entity.*;
import com.brainrush.live.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Component
public class FootballDataLoader {
    private static final Logger log=LoggerFactory.getLogger(FootballDataLoader.class);
    private static final Instant VERIFIED_AT=Instant.parse("2026-11-27T10:01:11Z");
    private final FootballPlayerRepository players;private final FootballClubRepository clubs;private final CareerEntryRepository careers;private final ObjectMapper json;
    public FootballDataLoader(FootballPlayerRepository players,FootballClubRepository clubs,CareerEntryRepository careers,ObjectMapper json){this.players=players;this.clubs=clubs;this.careers=careers;this.json=json;}

    @EventListener(ApplicationReadyEvent.class) @Order(20) @Transactional
    public void load(){
        if(players.count()>0)return;
        var resource=new ClassPathResource("data/football-seed.json");
        if(!resource.exists()){log.warn("Football seed dataset is missing; run import-football-data.bat");return;}
        try(var input=resource.getInputStream()){
            var seeds=json.readValue(input,PlayerSeed[].class);var clubCache=new HashMap<String,FootballClub>();int careerRows=0;
            for(var row:seeds){
                var alternatives=new LinkedHashSet<String>();alternatives.add(row.displayName);alternatives.add(row.fullName);
                var player=players.save(new FootballPlayer(row.externalId,row.fullName,row.displayName,row.surname,"[]",json.writeValueAsString(alternatives),parseDate(row.birthDate),row.nationality,null,row.activePlayer,row.legend,row.difficulty,row.sourceName,row.sourceUrl,true,true,VERIFIED_AT));
                for(var item:row.careers){
                    var club=clubCache.get(item.clubExternalId);
                    if(club==null){club=clubs.findByExternalId(item.clubExternalId).orElseGet(()->clubs.save(new FootballClub(item.clubExternalId,notBlank(item.officialName,item.clubName),item.clubName,jsonArray(item.clubName,item.officialName),item.country,item.league,row.difficulty,"OpenFootballBase Data 1.26.0",item.sourceUrl,true,true,VERIFIED_AT)));clubCache.put(item.clubExternalId,club);}
                    careers.save(new CareerEntry(player,club,item.startYear,item.endYear,season(item.startYear),season(item.endYear),item.sequenceNumber,item.loan,item.reserveTeam,item.appearances,item.goals,"Wikipedia revision via OpenFootballBase",item.sourceUrl,"VERIFIED"));careerRows++;
                }
            }
            log.info("Loaded {} verified football players, {} career entries and {} clubs",players.count(),careerRows,clubs.count());
        }catch(Exception ex){throw new IllegalStateException("Cannot load football seed data",ex);}
    }
    private LocalDate parseDate(String value){try{return value!=null&&value.length()>=10?LocalDate.parse(value.substring(0,10)):null;}catch(Exception ignored){return null;}}
    private String season(Integer year){return year==null?null:year+"/"+String.valueOf(year+1).substring(2);}
    private String notBlank(String preferred,String fallback){return preferred==null||preferred.isBlank()?fallback:preferred;}
    private String jsonArray(String... values){try{return json.writeValueAsString(Arrays.stream(values).filter(Objects::nonNull).filter(v->!v.isBlank()).distinct().toList());}catch(Exception ex){return "[]";}}
    public static final class PlayerSeed {public String externalId,fullName,displayName,surname,birthDate,nationality,difficulty,sourceName,sourceUrl;public boolean activePlayer,legend;public CareerSeed[] careers;}
    public static final class CareerSeed {public String clubExternalId,clubName,officialName,country,league,sourceUrl;public Integer startYear,endYear,appearances,goals;public int sequenceNumber;public boolean loan,reserveTeam;}
}
