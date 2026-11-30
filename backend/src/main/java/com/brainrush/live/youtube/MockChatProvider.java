package com.brainrush.live.youtube;
import com.brainrush.live.dto.ChatMessage;
import org.springframework.stereotype.Component;
import java.util.function.Consumer;
@Component
public class MockChatProvider implements ChatProvider {
    private volatile Consumer<ChatMessage> consumer;
    public void start(Consumer<ChatMessage> consumer){this.consumer=consumer;} public void stop(){consumer=null;}
    public String status(){return consumer==null?"STOPPED":"CONNECTED";} public String providerName(){return "mock";}
    public void emit(ChatMessage message){var target=consumer;if(target!=null)target.accept(message);}
}
