package com.brainrush.live;

import com.brainrush.live.config.BrainRushProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(BrainRushProperties.class)
public class BrainRushLiveApplication {
    public static void main(String[] args) {
        SpringApplication.run(BrainRushLiveApplication.class, args);
    }
}
