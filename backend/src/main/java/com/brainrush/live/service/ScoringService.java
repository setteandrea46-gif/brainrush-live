package com.brainrush.live.service;

import com.brainrush.live.game.SpecialEvent;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {
    private final RuntimeSettingsService settings;
    public ScoringService(RuntimeSettingsService settings){this.settings=settings;}
    public int points(int rank,int newStreak,SpecialEvent event,String difficulty){
        var config=settings.current();
        int points=switch(rank){case 1->config.getFirstPoints();case 2->config.getSecondPoints();case 3->config.getThirdPoints();default->config.getOtherPoints();};
        if(event==SpecialEvent.GOLDEN) points*=2;
        if(event==SpecialEvent.BOSS) points*=3;
        return points;
    }
}
