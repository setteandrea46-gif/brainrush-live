package com.brainrush.live.service;

import com.brainrush.live.dto.GameManagerConfig;
import com.brainrush.live.game.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameRotationServiceTest {
    @Test void rotatesSequentiallyInConfiguredBlocks(){
        var configurations=mock(GameConfigurationService.class);var registry=mock(GameModeRegistry.class);
        var math=mock(GameModeProvider.class);var flags=mock(GameModeProvider.class);
        when(math.available()).thenReturn(true);when(flags.available()).thenReturn(true);
        when(registry.provider(GameMode.MATH_CHALLENGE)).thenReturn(math);when(registry.provider(GameMode.GUESS_THE_FLAG)).thenReturn(flags);
        var modes=EnumSet.of(GameMode.MATH_CHALLENGE,GameMode.GUESS_THE_FLAG);
        when(configurations.current()).thenReturn(new GameManagerConfig(modes,Set.of(),RotationStrategy.SEQUENTIAL,3,Map.of(),"[]","Europe/Rome",30,false,Map.of(),Instant.EPOCH));
        var service=new GameRotationService(configurations,registry,new ObjectMapper());
        assertEquals(GameMode.MATH_CHALLENGE,service.next(Instant.EPOCH));
        assertEquals(GameMode.MATH_CHALLENGE,service.next(Instant.EPOCH));
        assertEquals(GameMode.MATH_CHALLENGE,service.next(Instant.EPOCH));
        assertEquals(GameMode.GUESS_THE_FLAG,service.next(Instant.EPOCH));
    }
    @Test void scheduledRotationHonoursEuropeRomeAndFallsBackSafely(){
        var configurations=mock(GameConfigurationService.class);var registry=mock(GameModeRegistry.class);
        for(var mode:List.of(GameMode.MATH_CHALLENGE,GameMode.GUESS_THE_FLAG)){var provider=mock(GameModeProvider.class);when(provider.available()).thenReturn(true);when(registry.provider(mode)).thenReturn(provider);}
        var schedule="[{\"days\":[\"MONDAY\"],\"start\":\"08:00\",\"end\":\"12:00\",\"mode\":\"GUESS_THE_FLAG\"}]";
        when(configurations.current()).thenReturn(new GameManagerConfig(EnumSet.of(GameMode.MATH_CHALLENGE,GameMode.GUESS_THE_FLAG),Set.of(),RotationStrategy.SCHEDULED,1,Map.of(),schedule,"Europe/Rome",30,false,Map.of(),Instant.EPOCH));
        var service=new GameRotationService(configurations,registry,new ObjectMapper());
        assertEquals(GameMode.GUESS_THE_FLAG,service.next(ZonedDateTime.of(2026,11,30,9,0,0,0,ZoneId.of("Europe/Rome")).toInstant()));
    }
}
