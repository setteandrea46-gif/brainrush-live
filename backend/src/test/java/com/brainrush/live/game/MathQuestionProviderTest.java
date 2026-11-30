package com.brainrush.live.game;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.*;

class MathQuestionProviderTest {
    @Test void generatesEveryCategoryWithoutAmbiguousDivision(){
        var provider=new MathQuestionProvider(new Random(42));var categories=EnumSet.noneOf(QuestionCategory.class);
        for(int i=0;i<QuestionCategory.values().length;i++){var q=provider.generate(Difficulty.HARD,Set.of());categories.add(q.category());assertThat(q.prompt()).isNotBlank();assertThat(q.answer()).isNotNull();assertThat(q.structuredJson()).contains("ast");if(q.category()==QuestionCategory.DIVISION)assertThat(q.prompt()).doesNotContain("÷ 0");}
        assertThat(categories).containsExactlyInAnyOrder(QuestionCategory.values());
    }
    @Test void avoidsRecentSignatures(){var provider=new MathQuestionProvider(new Random(7));var first=provider.generate(Difficulty.EASY,Set.of());var second=provider.generate(Difficulty.EASY,Set.of(first.signature()));assertThat(second.signature()).isNotEqualTo(first.signature());}
}
