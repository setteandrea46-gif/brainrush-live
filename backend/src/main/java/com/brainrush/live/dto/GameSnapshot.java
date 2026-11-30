package com.brainrush.live.dto;

import com.brainrush.live.game.GameState;
import com.brainrush.live.game.GameMode;
import com.brainrush.live.game.SpecialEvent;
import java.time.Instant;
import java.util.List;

public record GameSnapshot(
        long version,
        String sessionId,
        GameState state,
        int roundNumber,
        GameMode gameMode,
        String prompt,
        String category,
        String difficulty,
        String answer,
        String explanation,
        String assetPath,
        String contentJson,
        Instant serverTime,
        Instant phaseStartedAt,
        Instant phaseEndsAt,
        SpecialEvent specialEvent,
        boolean demoMode,
        boolean competitive,
        String connectionStatus,
        long answersReceived,
        LeaderboardEntry winner,
        List<LeaderboardEntry> leaderboard,
        OverlaySettings overlaySettings) {
    public static GameSnapshot waiting(boolean demo){
        var now=Instant.now();
        return new GameSnapshot(0,"",GameState.WAITING,0,GameMode.MATH_CHALLENGE,"","","",null,null,null,"{}",now,now,now,SpecialEvent.NONE,demo,demo,"DISCONNECTED",0,null,List.of(),OverlaySettings.defaults());
    }
}
