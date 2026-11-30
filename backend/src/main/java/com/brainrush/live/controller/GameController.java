package com.brainrush.live.controller;

import com.brainrush.live.dto.*;
import com.brainrush.live.game.GameEngineService;
import com.brainrush.live.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class GameController {
    private final GameEngineService engine;private final LeaderboardService leaderboards;private final AnswerProcessingService answers;
    public GameController(GameEngineService engine,LeaderboardService leaderboards,AnswerProcessingService answers){this.engine=engine;this.leaderboards=leaderboards;this.answers=answers;}
    @GetMapping("/public/snapshot") public GameSnapshot snapshot(){return engine.current();}
    @GetMapping("/public/leaderboard") public List<LeaderboardEntry> leaderboard(){return leaderboards.overall(engine.source());}
    @GetMapping("/admin/game/current") public AdminCurrent adminCurrent(){return new AdminCurrent(engine.current(),engine.currentAnswer());}
    @PostMapping("/demo/message") public AnswerResult demoMessage(@RequestBody ManualMessage request){return answers.process(new ChatMessage("manual-"+UUID.randomUUID(),"DEMO",request.playerId()==null?"manual-player":request.playerId(),request.displayName()==null?"Manual Player":request.displayName(),request.text(),Instant.now()));}
    @PostMapping("/admin/game/{action}") public ResponseEntity<GameSnapshot> action(@PathVariable String action){
        var result=switch(action.toLowerCase()){case "start"->engine.start();case "pause"->engine.pause();case "resume"->engine.resume();case "stop"->engine.stop();case "skip"->engine.skip();default->null;};
        return result==null?ResponseEntity.badRequest().build():ResponseEntity.ok(result);
    }
    public record ManualMessage(String playerId,String displayName,String text){}
    public record AdminCurrent(GameSnapshot snapshot,String correctAnswer){}
}
