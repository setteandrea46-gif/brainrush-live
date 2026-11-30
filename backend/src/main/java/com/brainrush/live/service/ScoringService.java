package com.brainrush.live.service;

import com.brainrush.live.game.SpecialEvent;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {
    public int points(int rank,int newStreak,SpecialEvent event,String difficulty){
        int points=100+switch(rank){case 1->50;case 2->30;case 3->15;default->0;};
        points+=switch(newStreak){case 3->50;case 5->100;case 10->250;default->0;};
        if("EXPERT".equals(difficulty)) points+=75;
        if(event==SpecialEvent.GOLDEN) points*=2;
        if(event==SpecialEvent.BOSS) points*=3;
        return points;
    }
}
