package com.brainrush.live.game;

import java.math.BigDecimal;

public record QuestionData(
        QuestionCategory category,
        Difficulty difficulty,
        String prompt,
        BigDecimal answer,
        String explanation,
        String signature,
        String structuredJson) {
}
