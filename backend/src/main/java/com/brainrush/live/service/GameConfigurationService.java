package com.brainrush.live.service;

import com.brainrush.live.dto.GameManagerConfig;
import com.brainrush.live.entity.GameConfiguration;
import com.brainrush.live.game.*;
import com.brainrush.live.repository.GameConfigurationRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service
public class GameConfigurationService {
    private final GameConfigurationRepository repository;private final GameModeRegistry registry;private final ObjectMapper json;
    public GameConfigurationService(GameConfigurationRepository repository,GameModeRegistry registry,ObjectMapper json){this.repository=repository;this.registry=registry;this.json=json;}

    public GameManagerConfig current(){return toDto(load());}

    @Transactional
    public GameManagerConfig save(Update request){
        if(request.activeModes()==null||request.activeModes().isEmpty())throw new IllegalArgumentException("Select at least one game mode");
        int block=Math.max(1,Math.min(100,request.blockSize()));
        var configuration=load();var now=Instant.now();
        String desired=write(request.activeModes());String current=configuration.getActiveModesJson();
        String active=request.applyImmediately()?desired:current;String pending=request.applyImmediately()?null:desired;
        configuration.update(active,pending,(request.rotationStrategy()==null?RotationStrategy.SEQUENTIAL:request.rotationStrategy()).name(),block,
                write(request.weights()==null?Map.of():request.weights()),request.scheduleJson()==null?"[]":request.scheduleJson(),
                validZone(request.timezone()),Math.max(1,request.minimumRepeatGap()),request.adaptiveDifficulty(),now);
        return toDto(repository.save(configuration));
    }

    @Transactional public void applyPending(){var configuration=load();configuration.applyPending(Instant.now());repository.save(configuration);}
    public Set<GameMode> activeModes(){return readModes(load().getActiveModesJson());}
    public GameMode selectedMode(){return activeModes().stream().findFirst().orElse(GameMode.MATH_CHALLENGE);}
    @Transactional public GameManagerConfig select(GameMode mode){var c=load();c.update(write(Set.of(mode)),null,RotationStrategy.SEQUENTIAL.name(),1,"{}","[]",c.getTimezone(),c.getMinimumRepeatGap(),false,Instant.now());return toDto(repository.save(c));}
    public GameConfiguration entity(){return load();}

    private String validZone(String zone){try{java.time.ZoneId.of(zone);return zone;}catch(Exception ignored){return "Europe/Rome";}}
    private GameConfiguration load(){return repository.findById(1L).orElseThrow(()->new IllegalStateException("Game configuration migration is missing"));}
    private GameManagerConfig toDto(GameConfiguration c){return new GameManagerConfig(readModes(c.getActiveModesJson()),readModes(c.getPendingModesJson()),RotationStrategy.valueOf(c.getRotationStrategy()),c.getBlockSize(),readWeights(c.getWeightsJson()),c.getScheduleJson(),c.getTimezone(),c.getMinimumRepeatGap(),c.isAdaptiveDifficulty(),registry.counts(),c.getUpdatedAt());}
    private Set<GameMode> readModes(String value){if(value==null||value.isBlank())return Set.of();try{List<GameMode> modes=json.readValue(value,new TypeReference<>(){});return modes.isEmpty()?Set.of():EnumSet.copyOf(modes);}catch(Exception ex){throw new IllegalStateException("Invalid game mode configuration",ex);}}
    private Map<GameMode,Integer> readWeights(String value){try{return json.readValue(value,new TypeReference<EnumMap<GameMode,Integer>>(){});}catch(Exception ex){return Map.of();}}
    private String write(Object value){try{return json.writeValueAsString(value);}catch(Exception ex){throw new IllegalArgumentException("Configuration cannot be serialized",ex);}}

    public record Update(Set<GameMode> activeModes,RotationStrategy rotationStrategy,int blockSize,Map<GameMode,Integer> weights,String scheduleJson,String timezone,int minimumRepeatGap,boolean adaptiveDifficulty,boolean applyImmediately){}
}
