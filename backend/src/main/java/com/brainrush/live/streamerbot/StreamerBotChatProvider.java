package com.brainrush.live.streamerbot;

import com.brainrush.live.config.BrainRushProperties;
import com.brainrush.live.dto.AnswerResult;
import com.brainrush.live.dto.ChatMessage;
import com.brainrush.live.youtube.ChatProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class StreamerBotChatProvider implements ChatProvider {
    private static final Logger log=LoggerFactory.getLogger(StreamerBotChatProvider.class);
    private final BrainRushProperties props;private final ObjectMapper json;private final StreamerBotEventMapper mapper;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final ScheduledExecutorService scheduler=Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().name("streamerbot-reconnect-").factory());
    private final ArrayDeque<ReceivedMessage> recent=new ArrayDeque<>();private final AtomicLong receivedCount=new AtomicLong();private final AtomicBoolean reconnectScheduled=new AtomicBoolean();
    private volatile WebSocket socket;private volatile Function<ChatMessage,AnswerResult> processor;
    private volatile Runnable statusListener=()->{};
    private volatile String status="DISCONNECTED",version="",lastError="";private volatile Instant lastMessageAt;private volatile boolean manualStop=true,subscribed;
    private int failures;
    public StreamerBotChatProvider(BrainRushProperties props,ObjectMapper json,StreamerBotEventMapper mapper){this.props=props;this.json=json;this.mapper=mapper;}

    public void configure(Function<ChatMessage,AnswerResult> processor){this.processor=processor;}
    public void onStatusChange(Runnable listener){this.statusListener=listener==null?()->{}:listener;}
    @Override public void start(Consumer<ChatMessage> consumer){configure(message->{consumer.accept(message);return new AnswerResult(true,false,0,"FORWARDED");});connect();}
    public synchronized void connect(){
        manualStop=false;if(socket!=null&&(status.equals("CONNECTING")||status.equals("CONNECTED")))return;
        status="CONNECTING";subscribed=false;lastError="";String configured=props.streamerBot().url().replace("ws\\://","ws://");
        try{http.newWebSocketBuilder().connectTimeout(Duration.ofSeconds(4)).buildAsync(URI.create(configured),new Listener()).whenComplete((ws,error)->{if(error!=null){connectionFailed(error);return;}socket=ws;});}
        catch(Exception ex){connectionFailed(ex);}
    }
    @Override public synchronized void stop(){manualStop=true;subscribed=false;status="DISCONNECTED";var current=socket;socket=null;if(current!=null)current.sendClose(WebSocket.NORMAL_CLOSURE,"BrainRush disconnect");notifyStatus();}
    public StatusView view(){synchronized(recent){return new StatusView(status,"CONNECTED".equals(status),subscribed,props.streamerBot().url(),version,receivedCount.get(),lastMessageAt,lastError,List.copyOf(recent));}}
    @Override public String status(){return status;}@Override public String providerName(){return "streamer.bot";}

    private void onOpen(WebSocket webSocket){socket=webSocket;status="CONNECTED";failures=0;lastError="";reconnectScheduled.set(false);
        send(Map.of("request","GetInfo","id","brainrush-info"));send(Map.of("request","Subscribe","id","brainrush-youtube-message","events",Map.of("YouTube",List.of("Message"))));
        log.info("Connected to Streamer.bot at {}",props.streamerBot().url());
    }
    private void onPayload(String payload){
        try{JsonNode root=json.readTree(payload);
            if("brainrush-info".equals(root.path("id").asText())||"Hello".equalsIgnoreCase(root.path("request").asText()))version=root.path("info").path("version").asText(version);
            if("brainrush-youtube-message".equals(root.path("id").asText())&&"ok".equalsIgnoreCase(root.path("status").asText())){subscribed=true;status="CONNECTED";notifyStatus();return;}
            mapper.map(root).ifPresent(mapped->{receivedCount.incrementAndGet();lastMessageAt=Instant.now();AnswerResult result;
                if(mapped.testEvent())result=AnswerResult.rejected("STREAMERBOT_TEST_EVENT");
                else{var target=processor;result=target==null?AnswerResult.rejected("PIPELINE_NOT_READY"):target.apply(mapped.message());}
                var m=mapped.message();addRecent(new ReceivedMessage(m.messageId(),m.displayName(),m.profileImageUrl(),m.text(),m.publishedAt(),result.accepted(),result.correct(),result.awardedXp(),result.reason(),mapped.testEvent()));
            });
        }catch(Exception ex){lastError="Invalid Streamer.bot payload: "+ex.getMessage();log.warn(lastError);}
    }
    private void addRecent(ReceivedMessage message){synchronized(recent){recent.addFirst(message);while(recent.size()>30)recent.removeLast();}}
    private void send(Object value){var current=socket;if(current==null)return;try{current.sendText(json.writeValueAsString(value),true);}catch(Exception ex){connectionFailed(ex);}}
    private synchronized void connectionFailed(Throwable error){socket=null;subscribed=false;status="RECONNECTING";lastError=error.getMessage()==null?error.getClass().getSimpleName():error.getMessage();failures++;log.warn("Streamer.bot connection failed: {}",lastError);notifyStatus();scheduleReconnect();}
    private void notifyStatus(){try{statusListener.run();}catch(Exception ex){log.debug("Status listener not ready: {}",ex.getMessage());}}
    private void scheduleReconnect(){if(manualStop||!reconnectScheduled.compareAndSet(false,true))return;long delay=Math.min(30,1L<<Math.min(failures,5));scheduler.schedule(()->{reconnectScheduled.set(false);connect();},delay,TimeUnit.SECONDS);}
    @PreDestroy public void shutdown(){stop();scheduler.shutdownNow();}

    private final class Listener implements WebSocket.Listener{
        private final StringBuilder buffer=new StringBuilder();
        @Override public void onOpen(WebSocket webSocket){WebSocket.Listener.super.onOpen(webSocket);StreamerBotChatProvider.this.onOpen(webSocket);webSocket.request(1);}
        @Override public CompletionStage<?> onText(WebSocket webSocket,CharSequence data,boolean last){buffer.append(data);if(last){String payload=buffer.toString();buffer.setLength(0);onPayload(payload);}webSocket.request(1);return CompletableFuture.completedFuture(null);}
        @Override public CompletionStage<?> onClose(WebSocket webSocket,int statusCode,String reason){socket=null;subscribed=false;if(!manualStop){status="RECONNECTING";lastError="Closed "+statusCode+": "+reason;scheduleReconnect();}notifyStatus();return CompletableFuture.completedFuture(null);}
        @Override public void onError(WebSocket webSocket,Throwable error){connectionFailed(error);}
    }
    public record ReceivedMessage(String messageId,String displayName,String profileImageUrl,String text,Instant publishedAt,boolean accepted,boolean correct,int points,String result,boolean testEvent){}
    public record StatusView(String status,boolean connected,boolean subscribed,String url,String version,long messagesReceived,Instant lastMessageAt,String lastError,List<ReceivedMessage> recentMessages){}
}
