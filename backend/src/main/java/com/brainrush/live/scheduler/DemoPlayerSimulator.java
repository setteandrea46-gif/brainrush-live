package com.brainrush.live.scheduler;

import com.brainrush.live.dto.ChatMessage;
import com.brainrush.live.game.*;
import com.brainrush.live.service.AnswerProcessingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;import java.time.Instant;import java.util.*;import java.util.concurrent.ThreadLocalRandom;

@Component
public class DemoPlayerSimulator {
    private static final String[] NAMES={"NovaMind","PixelSage","QuickFox","LunaLogic","MathRider","ZenByte","AstroAce","IvySolve","NeonNerd","EchoPrime","ByteBolt","MiraMath","QuantumKid","OrbitOne"};
    private final GameEngineService engine;private final AnswerProcessingService processor;
    private int lastRound;private final Set<Integer> answered=new HashSet<>();
    public DemoPlayerSimulator(GameEngineService engine,AnswerProcessingService processor){this.engine=engine;this.processor=processor;}
    @Scheduled(fixedDelay=650,initialDelay=2500)
    public void simulate(){
        if(!engine.isDemo()||engine.current().state()!=GameState.COUNTDOWN)return;
        int round=engine.current().roundNumber();if(round!=lastRound){lastRound=round;answered.clear();}
        var random=ThreadLocalRandom.current();if(random.nextDouble()>.72)return;
        int index=random.nextInt(NAMES.length);if(!answered.add(index))return;
        var active=engine.activeRound().orElse(null);if(active==null)return;
        var question=active.getQuestion();boolean correct=random.nextDouble()<.68;
        String text;
        if(question.getGameMode()==GameMode.MATH_CHALLENGE){
            BigDecimal expected=new BigDecimal(question.getAnswer());
            text=correct?formatVariant(expected,index):expected.add(BigDecimal.valueOf(random.nextInt(1,8))).toPlainString();
        }else{
            text=correct?question.getAnswer():"definitely-not-the-answer";
        }
        String id="demo-r"+round+"-p"+index+"-"+UUID.randomUUID();
        var message=new ChatMessage(id,"DEMO","demo-player-"+index,NAMES[index],null,text,Instant.now());processor.process(message);
        if(random.nextDouble()<.04)processor.process(message);
    }
    private String formatVariant(BigDecimal answer,int variant){String plain=answer.stripTrailingZeros().toPlainString();return switch(variant%4){case 0->plain;case 1->"+"+plain;case 2->plain+".0";default->plain+",0";};}
}
