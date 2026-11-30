package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="game_session")
public class GameSession {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="public_id", nullable=false, unique=true) private String publicId;
    @Column(nullable=false) private String mode;
    @Column(nullable=false) private String status;
    @Column(name="started_at", nullable=false) private Instant startedAt;
    @Column(name="ended_at") private Instant endedAt;
    @Column(name="current_round_number", nullable=false) private int currentRoundNumber;
    protected GameSession() {}
    public GameSession(String mode, Instant now) {
        this.publicId=UUID.randomUUID().toString(); this.mode=mode; this.status="RUNNING"; this.startedAt=now;
    }
    public Long getId(){return id;} public String getPublicId(){return publicId;} public String getMode(){return mode;}
    public String getStatus(){return status;} public Instant getStartedAt(){return startedAt;} public int getCurrentRoundNumber(){return currentRoundNumber;}
    public int nextRound(){ return ++currentRoundNumber; }
    public void pause(){status="PAUSED";} public void resume(){status="RUNNING";}
    public void end(Instant at){status="ENDED";endedAt=at;}
}
