package com.brainrush.live.game;

import org.springframework.stereotype.Component;
import java.text.Normalizer;
import java.util.*;

@Component
public class TextAnswerMatcher {
    public String normalize(String value){
        if(value==null)return "";
        String text=Normalizer.normalize(value,Normalizer.Form.NFD).replaceAll("\\p{M}+","");
        return text.toLowerCase(Locale.ROOT).replace('’','\'').replaceAll("[^\\p{L}\\p{N}]+"," ").trim().replaceAll("\\s+"," ");
    }

    public boolean matches(String raw,Collection<String> accepted,boolean fuzzy){
        String candidate=normalize(stripCommand(raw));
        if(candidate.length()<2)return false;
        for(String answer:accepted){
            String target=normalize(answer);
            if(candidate.equals(target))return true;
            if(fuzzy&&target.length()>=6&&candidate.length()>=5){
                int limit=target.length()>=11?2:1;
                if(Math.abs(target.length()-candidate.length())<=limit&&damerauLevenshtein(candidate,target)<=limit)return true;
            }
        }
        return false;
    }

    private String stripCommand(String raw){
        String value=raw==null?"":raw.strip();
        return value.regionMatches(true,0,"!answer",0,7)?value.substring(7).strip():value;
    }

    int damerauLevenshtein(String left,String right){
        int[][] d=new int[left.length()+1][right.length()+1];
        for(int i=0;i<=left.length();i++)d[i][0]=i;
        for(int j=0;j<=right.length();j++)d[0][j]=j;
        for(int i=1;i<=left.length();i++)for(int j=1;j<=right.length();j++){
            int cost=left.charAt(i-1)==right.charAt(j-1)?0:1;
            d[i][j]=Math.min(Math.min(d[i-1][j]+1,d[i][j-1]+1),d[i-1][j-1]+cost);
            if(i>1&&j>1&&left.charAt(i-1)==right.charAt(j-2)&&left.charAt(i-2)==right.charAt(j-1))
                d[i][j]=Math.min(d[i][j],d[i-2][j-2]+cost);
        }
        return d[left.length()][right.length()];
    }
}
