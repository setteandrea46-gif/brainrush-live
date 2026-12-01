package com.brainrush.live.controller;
import com.brainrush.live.service.CloudflareTunnelService;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin/tiktok-live-studio-link")
public class TikTokLiveStudioLinkController{
 private final CloudflareTunnelService service;public TikTokLiveStudioLinkController(CloudflareTunnelService service){this.service=service;}
 @GetMapping public CloudflareTunnelService.StatusView status(){return service.view();}
 @PostMapping public CloudflareTunnelService.StatusView start(){return service.ensureStarted();}
 @DeleteMapping public CloudflareTunnelService.StatusView stop(){return service.stop();}
}
