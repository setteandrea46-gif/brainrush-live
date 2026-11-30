package com.brainrush.live.game;

import java.util.List;

public record GameQuestionData(
        GameMode mode,
        String category,
        Difficulty difficulty,
        String prompt,
        String answer,
        List<String> alternatives,
        String explanation,
        String signature,
        String contentId,
        String structuredJson,
        String publicPayloadJson,
        String revealPayloadJson,
        String assetPath,
        String sourceName,
        String sourceUrl) {
    public GameQuestionData {
        alternatives=alternatives==null?List.of():List.copyOf(alternatives);
        structuredJson=structuredJson==null?"{}":structuredJson;
        publicPayloadJson=publicPayloadJson==null?"{}":publicPayloadJson;
        revealPayloadJson=revealPayloadJson==null?"{}":revealPayloadJson;
    }
}
