package com.brainrush.live.controller;

import com.brainrush.live.dto.GameManagerConfig;
import com.brainrush.live.game.GameEngineService;
import com.brainrush.live.service.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin/game-manager")
public class GameManagerController {
    private final GameConfigurationService configurations;private final GameEngineService engine;private final GameRotationService rotation;
    public GameManagerController(GameConfigurationService configurations,GameEngineService engine,GameRotationService rotation){this.configurations=configurations;this.engine=engine;this.rotation=rotation;}
    @GetMapping public GameManagerConfig get(){return configurations.current();}
    @PutMapping public GameManagerConfig save(@RequestBody GameConfigurationService.Update request){var saved=configurations.save(request);if(request.applyImmediately()){rotation.forceReset();engine.skip();}return saved;}
}
