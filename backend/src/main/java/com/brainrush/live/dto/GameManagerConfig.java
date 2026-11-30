package com.brainrush.live.dto;

import com.brainrush.live.game.*;
import java.time.Instant;
import java.util.*;

public record GameManagerConfig(
        Set<GameMode> activeModes,
        Set<GameMode> pendingModes,
        RotationStrategy rotationStrategy,
        int blockSize,
        Map<GameMode,Integer> weights,
        String scheduleJson,
        String timezone,
        int minimumRepeatGap,
        boolean adaptiveDifficulty,
        Map<GameMode,Long> availableQuestions,
        Instant updatedAt) {}
