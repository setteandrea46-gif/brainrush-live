package com.brainrush.live.controller;

import com.brainrush.live.youtube.YouTubeOAuthService;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import java.net.URI;import java.util.*;

@RestController
@RequestMapping("/api/youtube")
public class YouTubeController {
    private final YouTubeOAuthService oauth;public YouTubeController(YouTubeOAuthService oauth){this.oauth=oauth;}
    @GetMapping("/oauth/url") public Map<String,String> url(){return Map.of("url",oauth.authorizationUrl());}
    @GetMapping("/oauth/callback") public ResponseEntity<Void> callback(@RequestParam String code,@RequestParam String state){oauth.exchange(code,state);return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("/settings?youtube=connected")).build();}
    @GetMapping("/broadcasts") public List<YouTubeOAuthService.Broadcast> broadcasts(){return oauth.broadcasts();}
    @PostMapping("/select") public void select(@RequestBody Selection selection){oauth.select(selection.liveChatId());}
    @GetMapping("/status") public Map<String,Object> status(){return oauth.status();}
    @PostMapping("/reconnect") public void reconnect(){oauth.reconnect();}
    @DeleteMapping("/disconnect") public void disconnect(){oauth.disconnect();}
    public record Selection(String liveChatId){}
}
