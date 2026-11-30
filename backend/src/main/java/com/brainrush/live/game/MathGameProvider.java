package com.brainrush.live.game;

import com.brainrush.live.entity.Question;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
public class MathGameProvider implements GameModeProvider {
    private final MathQuestionProvider delegate;
    private final AnswerNormalizer normalizer;
    public MathGameProvider(MathQuestionProvider delegate,AnswerNormalizer normalizer){this.delegate=delegate;this.normalizer=normalizer;}
    @Override public GameMode mode(){return GameMode.MATH_CHALLENGE;}
    @Override public GameQuestionData generate(Difficulty difficulty,Set<String> excluded){
        var q=delegate.generate(difficulty,excluded);
        return new GameQuestionData(mode(),q.category().name(),difficulty,q.prompt(),q.answer().stripTrailingZeros().toPlainString(),
                java.util.List.of(),q.explanation(),q.signature(),q.signature(),q.structuredJson(),"{}","{}",null,"BrainRush procedural engine",null);
    }
    @Override public boolean matches(String raw,Question question){
        var parsed=normalizer.normalize(raw,false);
        return parsed.isPresent()&&normalizer.equivalent(new java.math.BigDecimal(question.getAnswer()),parsed.get());
    }
    @Override public long availableCount(){return Long.MAX_VALUE;}
}
