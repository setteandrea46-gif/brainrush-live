package com.brainrush.live.controller;

import com.brainrush.live.streamerbot.StreamerBotChatProvider;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/streamerbot")
public class StreamerBotController {
    private final StreamerBotChatProvider provider;
    public StreamerBotController(StreamerBotChatProvider provider){this.provider=provider;}
    @GetMapping("/status") public StreamerBotChatProvider.StatusView status(){return provider.view();}
    @PostMapping("/connect") public StreamerBotChatProvider.StatusView connect(){provider.connect();return provider.view();}
    @DeleteMapping("/disconnect") public StreamerBotChatProvider.StatusView disconnect(){provider.stop();return provider.view();}
}
