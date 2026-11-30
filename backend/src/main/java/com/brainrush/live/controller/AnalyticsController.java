package com.brainrush.live.controller;

import com.brainrush.live.game.GameEngineService;
import com.brainrush.live.repository.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final PlayerRepository players;private final PlayerAnswerRepository answers;private final QuestionRepository questions;private final GameEngineService engine;
    public AnalyticsController(PlayerRepository players,PlayerAnswerRepository answers,QuestionRepository questions,GameEngineService engine){this.players=players;this.answers=answers;this.questions=questions;this.engine=engine;}
    @GetMapping public Map<String,Object> summary(){return Map.of("uniqueParticipants",players.count(),"answersReceived",answers.count(),"questionsGenerated",questions.count(),"rounds",engine.current().roundNumber(),"connectionStatus",engine.current().connectionStatus(),"mode",engine.isDemo()?"DEMO":"LIVE");}
}
