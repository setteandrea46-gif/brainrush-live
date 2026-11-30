package com.brainrush.live.game;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TextAnswerMatcherTest {
    private final TextAnswerMatcher matcher=new TextAnswerMatcher();
    @Test void normalizesAccentsPunctuationUnicodeAndCommands(){
        assertTrue(matcher.matches("!answer  Zlatan Ibrahimović!",List.of("Zlatan Ibrahimovic"),true));
        assertTrue(matcher.matches("  Stati—Uniti  ",List.of("Stati Uniti"),true));
    }
    @Test void acceptsSmallTyposButRejectsShortOrUnrelatedAnswers(){
        assertTrue(matcher.matches("Cristaino Ronaldo",List.of("Cristiano Ronaldo"),true));
        assertFalse(matcher.matches("Inter",List.of("Internazionale"),true));
        assertFalse(matcher.matches("Brazil is playing tonight",List.of("Brazil"),true));
    }
}
