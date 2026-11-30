package com.brainrush.live.dto;
public record AnswerResult(boolean accepted,boolean correct,int awardedXp,String reason) {
    public static AnswerResult rejected(String reason){return new AnswerResult(false,false,0,reason);}
}
