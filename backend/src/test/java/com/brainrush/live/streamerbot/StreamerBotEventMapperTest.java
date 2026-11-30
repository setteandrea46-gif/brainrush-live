package com.brainrush.live.streamerbot;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StreamerBotEventMapperTest {
    private final ObjectMapper json=new ObjectMapper();private final StreamerBotEventMapper mapper=new StreamerBotEventMapper();
    @Test void mapsOfficialYouTubeMessagePayload() throws Exception{
        var root=json.readTree("""
          {"timeStamp":"2026-11-30T15:00:00Z","event":{"source":"YouTube","type":"Message"},"data":{"message":" 11 ","eventId":"yt-message-1","publishedAt":"2026-11-30T15:00:00Z","isTest":false,"user":{"id":"UC123","login":"alex","name":"Alex","profileImageUrl":"https://example.test/avatar.jpg"}}}
          """);
        var mapped=mapper.map(root).orElseThrow();var message=mapped.message();
        assertEquals("yt-message-1",message.messageId());assertEquals("YOUTUBE",message.source());assertEquals("UC123",message.authorChannelId());assertEquals("Alex",message.displayName());assertEquals("11",message.text());assertFalse(mapped.testEvent());
    }
    @Test void ignoresOtherEventsAndMalformedUsers() throws Exception{
        assertTrue(mapper.map(json.readTree("{\"event\":{\"source\":\"OBS\",\"type\":\"Message\"},\"data\":{}}" )).isEmpty());
        assertTrue(mapper.map(json.readTree("{\"event\":{\"source\":\"YouTube\",\"type\":\"Message\"},\"data\":{\"message\":\"11\",\"user\":{}}}" )).isEmpty());
    }
}
