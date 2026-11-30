package com.brainrush.live.game;

import java.util.Set;

public interface QuestionProvider {
    QuestionData generate(Difficulty difficulty, Set<String> recentSignatures);
    String providerName();
}
