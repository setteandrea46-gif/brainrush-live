package com.brainrush.live.service;

import com.brainrush.live.game.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class GameRotationService {
    private final GameConfigurationService configurations;private final GameModeRegistry registry;private final ObjectMapper json;
    private GameMode current;private int blockCounter;private int sequentialIndex=-1;
    public GameRotationService(GameConfigurationService configurations,GameModeRegistry registry,ObjectMapper json){this.configurations=configurations;this.registry=registry;this.json=json;}

    public synchronized GameMode next(Instant now){
        configurations.applyPending();var config=configurations.current();
        var modes=config.activeModes().stream().filter(mode->registry.provider(mode).available()).toList();
        if(modes.isEmpty())return GameMode.MATH_CHALLENGE;
        int block=Math.max(1,config.blockSize());
        if(current!=null&&modes.contains(current)&&blockCounter<block){blockCounter++;return current;}
        current=switch(config.rotationStrategy()){
            case RANDOM->randomDifferent(modes);
            case WEIGHTED->weighted(modes,config.weights());
            case SCHEDULED->scheduled(modes,config,now);
            case SEQUENTIAL,BLOCKS->modes.get(sequentialIndex=Math.floorMod(sequentialIndex+1,modes.size()));
        };
        blockCounter=1;return current;
    }
    public synchronized void forceReset(){current=null;blockCounter=0;}
    private GameMode randomDifferent(List<GameMode> modes){if(modes.size()==1)return modes.getFirst();GameMode next;do{next=modes.get(ThreadLocalRandom.current().nextInt(modes.size()));}while(next==current);return next;}
    private GameMode weighted(List<GameMode> modes,Map<GameMode,Integer> weights){int total=modes.stream().mapToInt(m->Math.max(0,weights.getOrDefault(m,0))).sum();if(total<=0)return randomDifferent(modes);int pick=ThreadLocalRandom.current().nextInt(total);for(var mode:modes){pick-=Math.max(0,weights.getOrDefault(mode,0));if(pick<0)return mode;}return modes.getFirst();}
    private GameMode scheduled(List<GameMode> fallback,com.brainrush.live.dto.GameManagerConfig config,Instant now){
        try{var zone=ZoneId.of(config.timezone());var local=now.atZone(zone);JsonNode entries=json.readTree(config.scheduleJson());for(JsonNode entry:entries){
            if(entry.has("days")&&!contains(entry.path("days"),local.getDayOfWeek().name()))continue;
            LocalTime start=LocalTime.parse(entry.path("start").asText("00:00")),end=LocalTime.parse(entry.path("end").asText("23:59"));
            boolean inside=end.isAfter(start)?!local.toLocalTime().isBefore(start)&&local.toLocalTime().isBefore(end):!local.toLocalTime().isBefore(start)||local.toLocalTime().isBefore(end);
            if(inside){GameMode mode=GameMode.valueOf(entry.path("mode").asText());if(fallback.contains(mode))return mode;}
        }}catch(Exception ignored){}
        return fallback.get(Math.floorMod(++sequentialIndex,fallback.size()));
    }
    private boolean contains(JsonNode values,String wanted){for(JsonNode value:values)if(wanted.equalsIgnoreCase(value.asText()))return true;return false;}
}
