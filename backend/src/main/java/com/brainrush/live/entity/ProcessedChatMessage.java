package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="processed_chat_message")
public class ProcessedChatMessage {
    @Id @Column(name="message_id") private String messageId;
    @Column(nullable=false) private String source;
    @Column(name="processed_at",nullable=false) private Instant processedAt;
    protected ProcessedChatMessage() {}
    public ProcessedChatMessage(String messageId,String source,Instant at){this.messageId=messageId;this.source=source;this.processedAt=at;}
}
