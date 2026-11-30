package com.brainrush.live.game;

import com.brainrush.live.entity.Question;
import java.util.Set;

public interface GameModeProvider {
    GameMode mode();
    GameQuestionData generate(Difficulty difficulty, Set<String> excludedContentIds);
    boolean matches(String rawAnswer, Question question);
    long availableCount();
    default boolean available(){return availableCount()>0;}
}
