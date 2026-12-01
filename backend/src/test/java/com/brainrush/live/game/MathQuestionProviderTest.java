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
    @Test void validatesTenThousandChallengingExpressions(){var provider=new MathQuestionProvider(new Random(20261201));var signatures=new HashSet<String>();for(int i=0;i<10_000;i++){var difficulty=Difficulty.values()[i%4];var q=provider.generate(difficulty,Set.of());assertThat(q.answer().stripTrailingZeros().scale()).isLessThanOrEqualTo(0);assertThat(q.answer().abs().intValue()).isLessThanOrEqualTo(4000);assertThat(q.explanation()).isNotBlank();assertThat(q.structuredJson()).contains("\"evaluated\":"+q.answer().intValue());assertThat(q.prompt()).doesNotMatch("^[0-9]+ [＋+×÷−-] [0-9]+$");signatures.add(q.signature());}assertThat(signatures.size()).isGreaterThan(3000);}
}
