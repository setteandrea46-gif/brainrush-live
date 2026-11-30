package com.brainrush.live.entity;

import com.brainrush.live.game.QuestionData;
import com.brainrush.live.game.GameQuestionData;
import com.brainrush.live.game.GameMode;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="question")
public class Question {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String category;
    @Column(name="game_mode",nullable=false) private String gameMode;
    @Column(nullable=false) private String difficulty;
    @Column(nullable=false) private String prompt;
    @Column(nullable=false) private String answer;
    @Column(nullable=false) private String explanation;
    @Column(nullable=false) private String signature;
    @Column(name="structured_json", nullable=false, length=4096) private String structuredJson;
    @Column(name="content_id") private String contentId;
    @Column(name="alternatives_json",nullable=false,length=8192) private String alternativesJson;
    @Column(name="public_payload_json",nullable=false,length=16384) private String publicPayloadJson;
    @Column(name="reveal_payload_json",nullable=false,length=16384) private String revealPayloadJson;
    @Column(name="asset_path") private String assetPath;
    @Column(name="source_name") private String sourceName;
    @Column(name="source_url") private String sourceUrl;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected Question() {}
    public Question(QuestionData data, Instant now) {
        category=data.category().name();gameMode=GameMode.MATH_CHALLENGE.name(); difficulty=data.difficulty().name(); prompt=data.prompt(); answer=data.answer().stripTrailingZeros().toPlainString();
        explanation=data.explanation(); signature=data.signature(); structuredJson=data.structuredJson();alternativesJson="[]";publicPayloadJson="{}";revealPayloadJson="{}"; createdAt=now;
    }
    public Question(GameQuestionData data,String alternativesJson,Instant now){
        gameMode=data.mode().name();category=data.category();difficulty=data.difficulty().name();prompt=data.prompt();answer=data.answer();explanation=data.explanation();signature=data.signature();
        contentId=data.contentId();this.alternativesJson=alternativesJson;structuredJson=data.structuredJson();publicPayloadJson=data.publicPayloadJson();revealPayloadJson=data.revealPayloadJson();
        assetPath=data.assetPath();sourceName=data.sourceName();sourceUrl=data.sourceUrl();createdAt=now;
    }
    public Long getId(){return id;} public String getCategory(){return category;} public String getDifficulty(){return difficulty;}
    public String getPrompt(){return prompt;} public String getAnswer(){return answer;} public String getExplanation(){return explanation;}
    public GameMode getGameMode(){return GameMode.valueOf(gameMode);} public String getContentId(){return contentId;} public String getAlternativesJson(){return alternativesJson;}
    public String getPublicPayloadJson(){return publicPayloadJson;} public String getRevealPayloadJson(){return revealPayloadJson;} public String getAssetPath(){return assetPath;}
    public String getSourceName(){return sourceName;} public String getSourceUrl(){return sourceUrl;}
}
