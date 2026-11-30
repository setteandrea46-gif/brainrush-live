package com.brainrush.live.dto;
import java.time.Instant;
public record ChatMessage(String messageId,String source,String authorChannelId,String displayName,String profileImageUrl,String text,Instant publishedAt) {}
