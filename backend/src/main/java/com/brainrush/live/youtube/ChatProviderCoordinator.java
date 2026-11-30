package com.brainrush.live.youtube;

import com.brainrush.live.config.BrainRushProperties;import com.brainrush.live.service.AnswerProcessingService;
import org.springframework.boot.context.event.ApplicationReadyEvent;import org.springframework.context.event.EventListener;import org.springframework.stereotype.Component;

@Component
public class ChatProviderCoordinator {
    private final BrainRushProperties props;private final YouTubeChatProvider youtube;private final AnswerProcessingService answers;
    public ChatProviderCoordinator(BrainRushProperties props,YouTubeChatProvider youtube,AnswerProcessingService answers){this.props=props;this.youtube=youtube;this.answers=answers;}
    @EventListener(ApplicationReadyEvent.class) public void start(){if(!"DEMO".equalsIgnoreCase(props.mode()))youtube.start(answers::process);}
}
