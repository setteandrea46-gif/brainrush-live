package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="player_answer", uniqueConstraints={@UniqueConstraint(columnNames="message_id"),@UniqueConstraint(columnNames={"round_id","player_id"})})
public class PlayerAnswer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="round_id") private GameRound round;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="player_id") private Player player;
    @Column(name="message_id",nullable=false) private String messageId;
    @Column(name="raw_answer",nullable=false) private String rawAnswer;
    @Column(name="normalized_answer") private String normalizedAnswer;
    @Column(nullable=false) private boolean correct;
    @Column(name="received_at",nullable=false) private Instant receivedAt;
    @Column(name="response_millis") private Long responseMillis;
    @Column(name="awarded_xp",nullable=false) private int awardedXp;
    protected PlayerAnswer() {}
    public PlayerAnswer(GameRound round, Player player, String messageId, String raw, String normalized, boolean correct, Instant at, Long responseMillis) {
        this.round=round;this.player=player;this.messageId=messageId;this.rawAnswer=raw;this.normalizedAnswer=normalized;this.correct=correct;this.receivedAt=at;this.responseMillis=responseMillis;
    }
    public Long getId(){return id;} public Player getPlayer(){return player;} public boolean isCorrect(){return correct;}
    public Instant getReceivedAt(){return receivedAt;} public Long getResponseMillis(){return responseMillis;} public int getAwardedXp(){return awardedXp;}
    public void award(int xp){awardedXp=xp;}
}
