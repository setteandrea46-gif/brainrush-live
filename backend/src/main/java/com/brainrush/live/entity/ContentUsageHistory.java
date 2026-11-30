package com.brainrush.live.entity;

import com.brainrush.live.game.GameMode;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="content_usage_history")
public class ContentUsageHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="game_mode",nullable=false) private String gameMode;
    @Column(name="content_id",nullable=false) private String contentId;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="round_id") private GameRound round;
    @Column(name="used_at",nullable=false) private Instant usedAt;
    protected ContentUsageHistory(){}
    public ContentUsageHistory(GameMode mode,String contentId,GameRound round,Instant usedAt){this.gameMode=mode.name();this.contentId=contentId;this.round=round;this.usedAt=usedAt;}
}
