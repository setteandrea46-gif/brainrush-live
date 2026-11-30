package com.brainrush.live.streamerbot;

import com.brainrush.live.dto.ChatMessage;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
public class StreamerBotEventMapper {
    public Optional<MappedMessage> map(JsonNode root){
        var event=root.path("event");
        if(!"youtube".equalsIgnoreCase(event.path("source").asText())||!"message".equalsIgnoreCase(event.path("type").asText()))return Optional.empty();
        var data=root.path("data");var user=data.path("user");
        String text=data.path("message").asText("").strip();String userId=user.path("id").asText("").strip();
        if(text.isBlank()||userId.isBlank())return Optional.empty();
        String displayName=user.path("name").asText(user.path("login").asText("Player"));
        String image=user.path("profileImageUrl").isTextual()?user.path("profileImageUrl").asText():null;
        Instant published=parseInstant(data.path("publishedAt").asText(null),parseInstant(root.path("timeStamp").asText(root.path("timestamp").asText(null)),Instant.now()));
        String eventId=data.path("eventId").asText("").strip();
        if(eventId.isBlank())eventId="streamerbot-"+UUID.nameUUIDFromBytes((userId+"|"+text+"|"+published).getBytes(StandardCharsets.UTF_8));
        var message=new ChatMessage(eventId,"YOUTUBE",userId,displayName,image,text,published);
        return Optional.of(new MappedMessage(message,data.path("isTest").asBoolean(false)));
    }
    private Instant parseInstant(String raw,Instant fallback){
        if(raw==null||raw.isBlank())return fallback;
        try{return Instant.parse(raw);}catch(Exception ignored){try{return OffsetDateTime.parse(raw).toInstant();}catch(Exception alsoIgnored){return fallback;}}
    }
    public record MappedMessage(ChatMessage message,boolean testEvent){}
}
