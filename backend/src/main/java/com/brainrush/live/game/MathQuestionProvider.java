package com.brainrush.live.game;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.*;
import java.util.random.RandomGenerator;

@Component
public class MathQuestionProvider implements QuestionProvider {
    private final RandomGenerator random;
    private int categoryCursor;

    public MathQuestionProvider() { this(RandomGenerator.getDefault()); }
    MathQuestionProvider(RandomGenerator random) { this.random = random; }

    @Override public String providerName() { return "procedural-math"; }

    @Override
    public synchronized QuestionData generate(Difficulty difficulty, Set<String> recent) {
        var categories = QuestionCategory.values();
        for (int attempt=0; attempt<60; attempt++) {
            var category = categories[Math.floorMod(categoryCursor++ + attempt, categories.length)];
            var question = generateCategory(category, difficulty);
            if (!recent.contains(question.signature())) return question;
        }
        return generateCategory(categories[random.nextInt(categories.length)], difficulty);
    }

    private QuestionData generateCategory(QuestionCategory category, Difficulty difficulty) {
        int scale = switch (difficulty) { case EASY -> 12; case MEDIUM -> 30; case HARD -> 75; case EXPERT -> 150; };
        return switch (category) {
            case ADDITION -> binary(category,difficulty,between(2,scale),between(2,scale),"+","Add the two numbers.",(a,b)->a+b);
            case SUBTRACTION -> binary(category,difficulty,between(2,scale),between(2,scale),"−","Subtract the second number from the first.",(a,b)->a-b);
            case MULTIPLICATION -> binary(category,difficulty,between(2,Math.max(10,scale/3)),between(2,Math.max(10,scale/3)),"×","Multiply the two numbers.",(a,b)->a*b);
            case DIVISION -> {
                int divisor=between(2,Math.max(8,scale/4)); int answer=between(2,Math.max(10,scale/3)); int dividend=divisor*answer;
                yield data(category,difficulty,dividend+" ÷ "+divisor,answer,"Divide "+dividend+" by "+divisor,"div("+dividend+","+divisor+")");
            }
            case OPERATOR_PRECEDENCE -> {
                int a=between(4,scale), b=between(2,10), c=between(2,9); int answer=a-b*c;
                yield data(category,difficulty,a+" − "+b+" × "+c,answer,"Multiply first: "+b+" × "+c+" = "+(b*c)+", then subtract.","sub("+a+",mul("+b+","+c+"))");
            }
            case PARENTHESES -> {
                int d=between(2,8), result=between(3,Math.max(8,scale/3)), b=between(2,10), a=result*d-b;
                yield data(category,difficulty,"("+a+" + "+b+") ÷ "+d,result,"Solve the parentheses first, then divide.","div(add("+a+","+b+"),"+d+")");
            }
            case SIMPLE_EQUATION -> {
                int x=between(2,scale), add=between(2,Math.max(8,scale/2)), total=x+add;
                yield data(category,difficulty,"x + "+add+" = "+total,x,"Subtract "+add+" from both sides.","eq(add(x,"+add+"),"+total+")");
            }
            case MISSING_NUMBER -> {
                int a=between(2,scale), missing=between(2,Math.max(10,scale/2)), total=a+missing;
                yield data(category,difficulty,a+" + ? = "+total,missing,"Subtract "+a+" from "+total+".","missing(add("+a+",?),"+total+")");
            }
            case SEQUENCE -> {
                int start=between(1,8), factor=difficulty.ordinal()>=2?3:2; int a=start,b=a*factor,c=b*factor,d=c*factor,answer=d*factor;
                yield data(category,difficulty,a+", "+b+", "+c+", "+d+", ?",answer,"Each number is multiplied by "+factor+".","sequence("+start+",x"+factor+")");
            }
            case PERCENTAGE -> {
                int percent=random.nextBoolean()?10:25; int base=between(2,Math.max(5,scale/5))*20; int answer=base*percent/100;
                yield data(category,difficulty,percent+"% of "+base,answer,"Convert the percentage to a fraction and multiply.","percent("+percent+","+base+")");
            }
            case NUMERIC_LOGIC -> {
                int n=between(3,Math.max(7,scale/8)), answer=n*n;
                yield data(category,difficulty,"If 3 → 9, 4 → 16, then "+n+" → ?",answer,"The rule squares each number.","square("+n+")");
            }
        };
    }

    private interface Op { int apply(int a,int b); }
    private QuestionData binary(QuestionCategory c,Difficulty d,int a,int b,String symbol,String explanation,Op op){
        int answer=op.apply(a,b); return data(c,d,a+" "+symbol+" "+b,answer,explanation,c.name().toLowerCase()+"("+a+","+b+")");
    }
    private QuestionData data(QuestionCategory c,Difficulty d,String prompt,int answer,String explanation,String structured){
        return new QuestionData(c,d,prompt,BigDecimal.valueOf(answer),explanation,structured,"{\"ast\":\""+structured+"\"}");
    }
    private int between(int min,int max){ return random.nextInt(min,max+1); }
}
