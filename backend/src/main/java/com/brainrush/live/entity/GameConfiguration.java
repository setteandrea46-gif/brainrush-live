package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="game_configuration")
public class GameConfiguration {
    @Id private Long id=1L;
    @Column(name="active_modes_json",nullable=false) private String activeModesJson;
    @Column(name="pending_modes_json") private String pendingModesJson;
    @Column(name="rotation_strategy",nullable=false) private String rotationStrategy;
    @Column(name="block_size",nullable=false) private int blockSize;
    @Column(name="weights_json",nullable=false) private String weightsJson;
    @Column(name="schedule_json",nullable=false) private String scheduleJson;
    @Column(nullable=false) private String timezone;
    @Column(name="minimum_repeat_gap",nullable=false) private int minimumRepeatGap;
    @Column(name="adaptive_difficulty",nullable=false) private boolean adaptiveDifficulty;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected GameConfiguration(){}
    public Long getId(){return id;} public String getActiveModesJson(){return activeModesJson;} public String getPendingModesJson(){return pendingModesJson;}
    public String getRotationStrategy(){return rotationStrategy;} public int getBlockSize(){return blockSize;} public String getWeightsJson(){return weightsJson;}
    public String getScheduleJson(){return scheduleJson;} public String getTimezone(){return timezone;} public int getMinimumRepeatGap(){return minimumRepeatGap;}
    public boolean isAdaptiveDifficulty(){return adaptiveDifficulty;} public Instant getUpdatedAt(){return updatedAt;}
    public void update(String active,String pending,String strategy,int block,String weights,String schedule,String timezone,int repeatGap,boolean adaptive,Instant now){
        activeModesJson=active;pendingModesJson=pending;rotationStrategy=strategy;blockSize=block;weightsJson=weights;scheduleJson=schedule;this.timezone=timezone;minimumRepeatGap=repeatGap;adaptiveDifficulty=adaptive;updatedAt=now;
    }
    public void queue(String pending,Instant now){pendingModesJson=pending;updatedAt=now;}
    public void applyPending(Instant now){if(pendingModesJson!=null){activeModesJson=pendingModesJson;pendingModesJson=null;updatedAt=now;}}
}
