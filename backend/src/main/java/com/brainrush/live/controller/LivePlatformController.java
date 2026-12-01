package com.brainrush.live.controller;
import com.brainrush.live.service.LivePlatformService;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin/platform") public class LivePlatformController{
 private final LivePlatformService service;public LivePlatformController(LivePlatformService service){this.service=service;}@GetMapping public View get(){return new View(service.current());}@PutMapping public View select(@RequestBody View view){return new View(service.select(view.platform()));}public record View(LivePlatformService.Platform platform){}
}
