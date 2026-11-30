package com.brainrush.live.service;
import com.brainrush.live.game.SpecialEvent;import org.junit.jupiter.api.Test;import static org.assertj.core.api.Assertions.*;
class ScoringServiceTest {
    private final ScoringService scoring=new ScoringService();
    @Test void appliesDifficultyRanksStreaksAndMultipliers(){assertThat(scoring.points(1,1,SpecialEvent.NONE,"EASY")).isEqualTo(150);assertThat(scoring.points(2,3,SpecialEvent.NONE,"MEDIUM")).isEqualTo(230);assertThat(scoring.points(3,5,SpecialEvent.GOLDEN,"HARD")).isEqualTo(630);assertThat(scoring.points(1,10,SpecialEvent.BOSS,"EXPERT")).isEqualTo(1800);}
}
