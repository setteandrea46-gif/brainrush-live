package com.brainrush.live.entity;

import com.brainrush.live.game.Difficulty;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="game_runtime_settings")
public class GameRuntimeSettings {
    @Id private Long id;
    @Column(name="countdown_seconds") private int countdownSeconds;
    @Column(name="reveal_seconds") private int revealSeconds;
    @Column(name="grace_seconds") private int graceSeconds;
    @Column(name="first_points") private int firstPoints;
    @Column(name="second_points") private int secondPoints;
    @Column(name="third_points") private int thirdPoints;
    @Column(name="other_points") private int otherPoints;
    @Column(name="leaderboard_size") private int leaderboardSize;
    @Column(name="show_wrong_answers") private boolean showWrongAnswers;
    @Column(name="show_profile_images") private boolean showProfileImages;
    @Column(name="audio_enabled") private boolean audioEnabled;
    private String difficulty;
    @Column(name="updated_at") private Instant updatedAt;
    protected GameRuntimeSettings(){}
    public Long getId(){return id;} public int getCountdownSeconds(){return countdownSeconds;} public int getRevealSeconds(){return revealSeconds;} public int getGraceSeconds(){return graceSeconds;}
    public int getFirstPoints(){return firstPoints;} public int getSecondPoints(){return secondPoints;} public int getThirdPoints(){return thirdPoints;} public int getOtherPoints(){return otherPoints;}
    public int getLeaderboardSize(){return leaderboardSize;} public boolean isShowWrongAnswers(){return showWrongAnswers;} public boolean isShowProfileImages(){return showProfileImages;} public boolean isAudioEnabled(){return audioEnabled;}
    public Difficulty getDifficulty(){try{return Difficulty.valueOf(difficulty);}catch(Exception e){return Difficulty.MEDIUM;}} public Instant getUpdatedAt(){return updatedAt;}
    public void update(int countdown,int reveal,int grace,int first,int second,int third,int other,int size,boolean wrong,boolean profiles,boolean audio,Difficulty level){
        countdownSeconds=clamp(countdown,5,120);revealSeconds=clamp(reveal,2,30);graceSeconds=clamp(grace,0,30);firstPoints=clamp(first,0,1000);secondPoints=clamp(second,0,1000);thirdPoints=clamp(third,0,1000);otherPoints=clamp(other,0,1000);leaderboardSize=clamp(size,3,10);showWrongAnswers=wrong;showProfileImages=profiles;audioEnabled=audio;difficulty=(level==null?Difficulty.MEDIUM:level).name();updatedAt=Instant.now();
    }
    private int clamp(int value,int min,int max){return Math.max(min,Math.min(max,value));}
}
