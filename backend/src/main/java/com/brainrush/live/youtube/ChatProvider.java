package com.brainrush.live.youtube;
import com.brainrush.live.dto.ChatMessage;
import java.util.function.Consumer;
public interface ChatProvider { void start(Consumer<ChatMessage> consumer); void stop(); String status(); String providerName(); }
