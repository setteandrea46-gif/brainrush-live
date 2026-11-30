package com.brainrush.live.service;

import com.brainrush.live.dto.LeaderboardEntry;
import com.brainrush.live.entity.PlayerStatistics;
import com.brainrush.live.repository.PlayerStatisticsRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LeaderboardService {
    private final PlayerStatisticsRepository repository;
    public LeaderboardService(PlayerStatisticsRepository repository){this.repository=repository;}
    public List<LeaderboardEntry> overall(String source){return repository.findTop100ByPlayerSourceOrderByTotalXpDesc(source).stream().map(this::map).toList();}
    public LeaderboardEntry map(PlayerStatistics s){
        int level=levelFor(s.getTotalXp());
        return new LeaderboardEntry(s.getPlayer().getId(),s.getPlayer().getDisplayName(),s.getPlayer().getProfileImageUrl(),s.getTotalXp(),s.getWins(),s.getCurrentStreak(),Math.round(s.getAccuracy()*1000)/10.0,level,levelName(level));
    }
    static int levelFor(long xp){return Math.max(1,(int)Math.floor(Math.sqrt(xp/100.0))+1);}
    static String levelName(int level){if(level>=50)return "Legend";if(level>=20)return "Genius";if(level>=10)return "Brain Master";if(level>=5)return "Challenger";return "Beginner";}
}
