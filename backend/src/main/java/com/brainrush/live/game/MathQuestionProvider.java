package com.brainrush.live.game;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.*;
import java.util.random.RandomGenerator;

/** Procedural mental-math generator. Expressions are evaluated while built; external input is never evaluated. */
@Component
public class MathQuestionProvider implements QuestionProvider {
    private final RandomGenerator random; private int categoryCursor;
    public MathQuestionProvider(){this(RandomGenerator.getDefault());}
    MathQuestionProvider(RandomGenerator random){this.random=random;}
    @Override public String providerName(){return "procedural-mental-math";}
    @Override public synchronized QuestionData generate(Difficulty difficulty,Set<String> recent){
        var categories=QuestionCategory.values(); var level=difficulty==null?Difficulty.MEDIUM:difficulty;
        for(int attempt=0;attempt<120;attempt++){var c=categories[Math.floorMod(categoryCursor+++attempt,categories.length)];var q=generateCategory(c,level);if(!recent.contains(q.signature()))return q;}
        return generateCategory(categories[random.nextInt(categories.length)],level);
    }
    private QuestionData generateCategory(QuestionCategory c,Difficulty d){return switch(c){
        case ADDITION -> precedence(c,d,false); case SUBTRACTION -> precedence(c,d,true);
        case MULTIPLICATION -> combinedMultiplication(c,d); case DIVISION -> combinedDivision(c,d);
        case OPERATOR_PRECEDENCE -> precedence(c,d,random.nextBoolean()); case PARENTHESES -> parentheses(c,d);
        case NESTED_PARENTHESES -> nested(c,d); case PERCENTAGE -> percentage(c,d); case POWER -> power(c,d);
        case SQUARE_ROOT -> squareRoot(c,d); case SIMPLE_EQUATION -> equation(c,d); case MISSING_NUMBER -> missing(c,d);
        case SEQUENCE -> sequence(c,d); case NUMERIC_LOGIC -> logic(c,d); case MENTAL_SHORTCUT -> mentalShortcut(c,d);
    };}
    private QuestionData precedence(QuestionCategory c,Difficulty d,boolean subtract){
        int a=between(d==Difficulty.EASY?25:40,d==Difficulty.EXPERT?180:125),b=between(6,18),m=between(3,12),tail=d.ordinal()>=1?between(6,35):0;
        int product=b*m,answer=subtract?a-product+tail:a+product-tail;String op=subtract?"−":"+",tailOp=subtract?"+":"−";
        return data(c,d,a+" "+op+" "+b+" × "+m+(tail>0?" "+tailOp+" "+tail:""),answer,b+" × "+m+" = "+product+" · Result = "+answer,"precedence:"+a+":"+op+":"+b+":"+m+":"+tail);
    }
    private QuestionData combinedMultiplication(QuestionCategory c,Difficulty d){int a=between(8,d.ordinal()>=2?28:18),b=between(5,14),add=between(12,65),sub=between(4,25),answer=a*b+add-sub;return data(c,d,a+" × "+b+" + "+add+" − "+sub,answer,a+" × "+b+" = "+(a*b)+" · Result = "+answer,"mulmix:"+a+":"+b+":"+add+":"+sub);}
    private QuestionData combinedDivision(QuestionCategory c,Difficulty d){int divisor=between(4,16),quotient=between(7,28),m=between(3,13),add=between(8,30),dividend=divisor*quotient,answer=quotient+add*m;return data(c,d,dividend+" ÷ "+divisor+" + "+add+" × "+m,answer,dividend+" ÷ "+divisor+" = "+quotient+" · "+add+" × "+m+" = "+(add*m)+" · Total = "+answer,"divmix:"+dividend+":"+divisor+":"+add+":"+m);}
    private QuestionData parentheses(QuestionCategory c,Difficulty d){int divisor=between(3,12),inside=divisor*between(4,14),left=between(8,inside-2),right=inside-left,m=between(2,d.ordinal()>=2?9:6),answer=inside/divisor*m;return data(c,d,"("+left+" + "+right+") ÷ "+divisor+" × "+m,answer,left+" + "+right+" = "+inside+" · "+inside+" ÷ "+divisor+" = "+(inside/divisor)+" · × "+m+" = "+answer,"paren:"+left+":"+right+":"+divisor+":"+m);}
    private QuestionData nested(QuestionCategory c,Difficulty d){int x=between(4,12),y=between(3,9),inner=between(4,10),z=between(2,7),answer=x+y*(inner+z);return data(c,d,x+" + "+y+" × ("+inner+" + "+z+")",answer,inner+" + "+z+" = "+(inner+z)+" · "+y+" × "+(inner+z)+" = "+(y*(inner+z))+" · + "+x+" = "+answer,"nested:"+x+":"+y+":"+inner+":"+z);}
    private QuestionData percentage(QuestionCategory c,Difficulty d){int[] ps={10,20,25,50,75};int p=ps[random.nextInt(ps.length)],base=between(6,36)*20,m=between(3,12),add=between(2,8),part=base*p/100,answer=part+add*m;return data(c,d,p+"% of "+base+" + "+add+" × "+m,answer,p+"% of "+base+" = "+part+" · "+add+" × "+m+" = "+(add*m)+" · Total = "+answer,"percent:"+p+":"+base+":"+add+":"+m);}
    private QuestionData power(QuestionCategory c,Difficulty d){int a=between(8,19),b=between(3,a-2),tail=between(5,25),answer=a*a-b*b+tail;return data(c,d,a+"² − "+b+"² + "+tail,answer,a+"² = "+(a*a)+" · "+b+"² = "+(b*b)+" · Result = "+answer,"power:"+a+":"+b+":"+tail);}
    private QuestionData squareRoot(QuestionCategory c,Difficulty d){int root=between(6,20),m=between(4,12),add=between(8,40),answer=root*m+add;return data(c,d,"√"+(root*root)+" × "+m+" + "+add,answer,"√"+(root*root)+" = "+root+" · "+root+" × "+m+" = "+(root*m)+" · + "+add+" = "+answer,"sqrt:"+root+":"+m+":"+add);}
    private QuestionData equation(QuestionCategory c,Difficulty d){int x=between(8,45),m=between(2,9),add=between(12,70),total=x*m+add;return data(c,d,m+"x + "+add+" = "+total,x,"Subtract "+add+": "+(total-add)+" · Divide by "+m+": x = "+x,"equation:"+m+":"+add+":"+total);}
    private QuestionData missing(QuestionCategory c,Difficulty d){int missing=between(6,30),m=between(3,12),add=between(10,55),total=missing*m+add;return data(c,d,"? × "+m+" + "+add+" = "+total,missing,total+" − "+add+" = "+(total-add)+" · ÷ "+m+" = "+missing,"missing:"+missing+":"+m+":"+add);}
    private QuestionData sequence(QuestionCategory c,Difficulty d){int start=between(3,15),step=between(3,12),bonus=between(1,5),a=start,b=a+step,c1=b+step+bonus,c2=c1+step+bonus*2,answer=c2+step+bonus*3;return data(c,d,a+", "+b+", "+c1+", "+c2+", ?",answer,"Add "+step+", then increase that addition by "+bonus+" each time.","sequence:"+start+":"+step+":"+bonus);}
    private QuestionData logic(QuestionCategory c,Difficulty d){int n=between(5,14),offset=between(2,8),answer=n*n+offset;return data(c,d,"Rule: 4 → "+(16+offset)+", 6 → "+(36+offset)+", "+n+" → ?",answer,"Square the number, then add "+offset+".","logic:"+n+":"+offset);}
    private QuestionData mentalShortcut(QuestionCategory c,Difficulty d){int n=between(11,39),sub=between(20,90),answer=n*100-sub;return data(c,d,n+" × 25 × 4 − "+sub,answer,"25 × 4 = 100 · "+n+" × 100 = "+(n*100)+" · − "+sub+" = "+answer,"shortcut:"+n+":"+sub);}
    private QuestionData data(QuestionCategory c,Difficulty d,String prompt,int answer,String explanation,String signature){if(Math.abs(answer)>4000)throw new IllegalStateException("Mental-math result out of range");String safe=signature.replace("\"","\\\"");return new QuestionData(c,d,prompt,BigDecimal.valueOf(answer),explanation,signature,"{\"ast\":\""+safe+"\",\"evaluated\":"+answer+"}");}
    private int between(int min,int max){return random.nextInt(min,max+1);}
}
