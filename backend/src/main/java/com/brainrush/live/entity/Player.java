package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "player", uniqueConstraints = @UniqueConstraint(columnNames = {"external_id", "source"}))
public class Player {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="external_id", nullable=false) private String externalId;
    @Column(name="display_name", nullable=false) private String displayName;
    @Column(nullable=false) private String source;
    @Column(name="profile_image_url") private String profileImageUrl;
    @Column(nullable=false) private boolean banned;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    @Column(name="last_seen_at", nullable=false) private Instant lastSeenAt;

    protected Player() {}
    public Player(String externalId, String displayName, String source, Instant now) {
        this.externalId = externalId; this.displayName = displayName; this.source = source;
        this.createdAt = now; this.lastSeenAt = now;
    }
    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getDisplayName() { return displayName; }
    public String getSource() { return source; }
    public String getProfileImageUrl(){return profileImageUrl;}
    public boolean isBanned() { return banned; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public void seenAs(String name, Instant at) { this.displayName = name; this.lastSeenAt = at; }
    public void seenAs(String name,String profileImageUrl,Instant at){seenAs(name,at);if(profileImageUrl!=null&&!profileImageUrl.isBlank())this.profileImageUrl=profileImageUrl;}
    public void setBanned(boolean banned) { this.banned = banned; }
}
