package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="player_statistics")
public class PlayerStatistics {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="player_id",unique=true) private Player player;
    @Column(name="total_xp",nullable=false) private long totalXp;
    @Column(nullable=false) private long games;
    @Column(name="correct_answers",nullable=false) private long correctAnswers;
    @Column(name="wrong_answers",nullable=false) private long wrongAnswers;
    @Column(nullable=false) private long wins;
    @Column(name="current_streak",nullable=false) private int currentStreak;
    @Column(name="best_streak",nullable=false) private int bestStreak;
    @Column(name="total_response_millis",nullable=false) private long totalResponseMillis;
    @Column(name="last_participation_at") private Instant lastParticipationAt;
    protected PlayerStatistics() {}
    public PlayerStatistics(Player player){this.player=player;}
    public Player getPlayer(){return player;} public long getTotalXp(){return totalXp;} public long getGames(){return games;}
    public long getCorrectAnswers(){return correctAnswers;} public long getWrongAnswers(){return wrongAnswers;} public long getWins(){return wins;}
    public int getCurrentStreak(){return currentStreak;} public int getBestStreak(){return bestStreak;}
    public double getAccuracy(){long total=correctAnswers+wrongAnswers;return total==0?0:(double)correctAnswers/total;}
    public void record(boolean correct,long responseMillis,int xp,boolean won,Instant at){
        games++;lastParticipationAt=at;totalXp+=xp;
        if(correct){correctAnswers++;currentStreak++;bestStreak=Math.max(bestStreak,currentStreak);totalResponseMillis+=Math.max(0,responseMillis);}else{wrongAnswers++;currentStreak=0;}
        if(won)wins++;
    }
}
