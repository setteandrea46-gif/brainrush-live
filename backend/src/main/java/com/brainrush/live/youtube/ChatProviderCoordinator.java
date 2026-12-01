package com.brainrush.live.youtube;

import com.brainrush.live.config.BrainRushProperties;import com.brainrush.live.service.AnswerProcessingService;import com.brainrush.live.streamerbot.StreamerBotChatProvider;import com.brainrush.live.tikfinity.TikFinityChatProvider;
import jakarta.annotation.PostConstruct;import org.springframework.stereotype.Component;

@Component
public class ChatProviderCoordinator {
    private final BrainRushProperties props;private final StreamerBotChatProvider streamerBot;private final TikFinityChatProvider tikFinity;
    public ChatProviderCoordinator(BrainRushProperties props,StreamerBotChatProvider streamerBot,TikFinityChatProvider tikFinity,AnswerProcessingService answers){this.props=props;this.streamerBot=streamerBot;this.tikFinity=tikFinity;streamerBot.configure(answers::process);tikFinity.configure(answers::process);}
    @PostConstruct public void start(){if(props.streamerBot().autoConnect())streamerBot.connect();if(props.tikFinity().autoConnect())tikFinity.connect();}
}
