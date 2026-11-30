package com.brainrush.live.dto;
public record LeaderboardEntry(long playerId,String displayName,String profileImageUrl,long xp,long wins,int streak,double accuracy,int level,String levelName) {}
