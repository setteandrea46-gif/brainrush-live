package com.brainrush.live.controller;
import com.brainrush.live.tikfinity.TikFinityChatProvider;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/tikfinity") public class TikFinityController{
 private final TikFinityChatProvider provider;public TikFinityController(TikFinityChatProvider provider){this.provider=provider;}
 @GetMapping("/status")public TikFinityChatProvider.StatusView status(){return provider.view();}@PostMapping("/connect")public TikFinityChatProvider.StatusView connect(){provider.connect();return provider.view();}@DeleteMapping("/disconnect")public TikFinityChatProvider.StatusView disconnect(){provider.stop();return provider.view();}
}
