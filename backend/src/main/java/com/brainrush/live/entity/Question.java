package com.brainrush.live.entity;

import com.brainrush.live.game.QuestionData;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="question")
public class Question {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String category;
    @Column(nullable=false) private String difficulty;
    @Column(nullable=false) private String prompt;
    @Column(nullable=false) private String answer;
    @Column(nullable=false) private String explanation;
    @Column(nullable=false) private String signature;
    @Column(name="structured_json", nullable=false, length=4096) private String structuredJson;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected Question() {}
    public Question(QuestionData data, Instant now) {
        category=data.category().name(); difficulty=data.difficulty().name(); prompt=data.prompt(); answer=data.answer().stripTrailingZeros().toPlainString();
        explanation=data.explanation(); signature=data.signature(); structuredJson=data.structuredJson(); createdAt=now;
    }
    public Long getId(){return id;} public String getCategory(){return category;} public String getDifficulty(){return difficulty;}
    public String getPrompt(){return prompt;} public String getAnswer(){return answer;} public String getExplanation(){return explanation;}
}
