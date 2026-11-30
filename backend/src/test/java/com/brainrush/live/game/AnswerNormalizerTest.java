package com.brainrush.live.game;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;

class AnswerNormalizerTest {
    private final AnswerNormalizer normalizer=new AnswerNormalizer();
    @Test void acceptsEquivalentNumericFormats(){for(String input:new String[]{"11","+11","11.0","11,0"})assertThat(normalizer.normalize(input,false)).contains(new BigDecimal("11"));}
    @Test void rejectsConversationalNumbersAndHonorsCommandMode(){assertThat(normalizer.normalize("I think it is 11",false)).isEmpty();assertThat(normalizer.normalize("11",true)).isEmpty();assertThat(normalizer.normalize("!answer 11,0",true)).contains(new BigDecimal("11"));}
    @Test void rejectsUnsafeOrUnboundedInput(){assertThat(normalizer.normalize("1e3",false)).isEmpty();assertThat(normalizer.normalize("1+10",false)).isEmpty();}
}
