package com.brainrush.live.game;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class GameModeRegistry {
    private final Map<GameMode,GameModeProvider> providers;
    public GameModeRegistry(List<GameModeProvider> providers){
        var map=new EnumMap<GameMode,GameModeProvider>(GameMode.class);
        providers.forEach(provider->map.put(provider.mode(),provider));
        this.providers=Map.copyOf(map);
    }
    public GameModeProvider provider(GameMode mode){
        var provider=providers.get(mode);
        if(provider==null)throw new IllegalStateException("No provider registered for "+mode);
        return provider;
    }
    public Map<GameMode,Long> counts(){
        var counts=new EnumMap<GameMode,Long>(GameMode.class);
        for(var mode:GameMode.values())counts.put(mode,providers.containsKey(mode)?providers.get(mode).availableCount():0L);
        return counts;
    }
}
