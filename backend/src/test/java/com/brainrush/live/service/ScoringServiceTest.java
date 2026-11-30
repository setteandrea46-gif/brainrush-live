package com.brainrush.live.service;
import com.brainrush.live.game.SpecialEvent;import com.brainrush.live.entity.GameRuntimeSettings;import org.junit.jupiter.api.Test;import static org.assertj.core.api.Assertions.*;import static org.mockito.Mockito.*;
class ScoringServiceTest {
    @Test void appliesPlacementPointsAndMultipliers(){var settings=mock(RuntimeSettingsService.class);var config=mock(GameRuntimeSettings.class);when(settings.current()).thenReturn(config);when(config.getFirstPoints()).thenReturn(7);when(config.getSecondPoints()).thenReturn(5);when(config.getThirdPoints()).thenReturn(3);when(config.getOtherPoints()).thenReturn(1);var scoring=new ScoringService(settings);assertThat(scoring.points(1,1,SpecialEvent.NONE,"EASY")).isEqualTo(7);assertThat(scoring.points(2,3,SpecialEvent.NONE,"MEDIUM")).isEqualTo(5);assertThat(scoring.points(3,5,SpecialEvent.GOLDEN,"HARD")).isEqualTo(6);assertThat(scoring.points(1,10,SpecialEvent.BOSS,"EXPERT")).isEqualTo(21);}
}
