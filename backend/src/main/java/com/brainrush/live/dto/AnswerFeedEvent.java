package com.brainrush.live.dto;
import java.time.Instant;
public record AnswerFeedEvent(long sequence,long playerId,String displayName,String profileImageUrl,boolean correct,int points,int rank,String text,Instant receivedAt){}
