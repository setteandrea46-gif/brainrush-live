package com.brainrush.live.controller;

import com.brainrush.live.dto.*;
import com.brainrush.live.game.GameEngineService;
import com.brainrush.live.game.GameMode;
import com.brainrush.live.entity.GameRuntimeSettings;
import com.brainrush.live.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class GameController {
    private final GameEngineService engine;private final LeaderboardService leaderboards;private final AnswerProcessingService answers;private final RuntimeSettingsService runtimeSettings;
    public GameController(GameEngineService engine,LeaderboardService leaderboards,AnswerProcessingService answers,RuntimeSettingsService runtimeSettings){this.engine=engine;this.leaderboards=leaderboards;this.answers=answers;this.runtimeSettings=runtimeSettings;}
    @GetMapping("/public/snapshot") public GameSnapshot snapshot(){return engine.current();}
    @GetMapping("/public/leaderboard") public List<LeaderboardEntry> leaderboard(){return leaderboards.overall(engine.source());}
    @GetMapping("/admin/game/current") public AdminCurrent adminCurrent(){return new AdminCurrent(engine.current(),engine.currentAnswer());}
    @PostMapping("/demo/message") public AnswerResult demoMessage(@RequestBody ManualMessage request){return answers.process(new ChatMessage("manual-"+UUID.randomUUID(),"DEMO",request.playerId()==null?"manual-player":request.playerId(),request.displayName()==null?"Manual Player":request.displayName(),request.profileImageUrl(),request.text(),Instant.now()));}
    @PostMapping("/admin/game/{action}") public ResponseEntity<GameSnapshot> action(@PathVariable String action){
        var result=switch(action.toLowerCase()){case "start"->engine.start();case "pause"->engine.pause();case "resume"->engine.resume();case "stop"->engine.stop();case "skip"->engine.skip();case "reveal"->engine.reveal();case "extra"->engine.extraTime();case "double"->engine.doublePoints();default->null;};
        return result==null?ResponseEntity.badRequest().build():ResponseEntity.ok(result);
    }
    @PostMapping("/admin/game/play") public GameSnapshot play(@RequestBody PlayRequest request){return engine.play(request.mode(),request.abortCurrent());}
    @GetMapping("/admin/settings") public GameRuntimeSettings settings(){return runtimeSettings.current();}
    @PutMapping("/admin/settings") public GameRuntimeSettings settings(@RequestBody RuntimeSettingsService.Update request){return runtimeSettings.update(request);}
    public record ManualMessage(String playerId,String displayName,String profileImageUrl,String text){}
    public record AdminCurrent(GameSnapshot snapshot,String correctAnswer){}
    public record PlayRequest(GameMode mode,boolean abortCurrent){}
}
