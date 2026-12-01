package com.brainrush.live.entity;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="live_platform_config")
public class LivePlatformConfig{
 @Id private Long id;private String platform;@Column(name="updated_at")private Instant updatedAt;
 protected LivePlatformConfig(){} public Long getId(){return id;}public String getPlatform(){return platform;}public Instant getUpdatedAt(){return updatedAt;}
 public void select(String value){platform=value;updatedAt=Instant.now();}
}
