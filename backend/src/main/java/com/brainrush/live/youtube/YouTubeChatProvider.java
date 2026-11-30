package com.brainrush.live.youtube;

import com.brainrush.live.config.BrainRushProperties;
import com.brainrush.live.dto.ChatMessage;
import com.fasterxml.jackson.databind.JsonNode;import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.slf4j.*;import org.springframework.stereotype.Component;
import java.net.URI;import java.net.http.*;import java.time.*;import java.util.concurrent.*;import java.util.function.Consumer;

@Component
public class YouTubeChatProvider implements ChatProvider {
    private static final Logger log=LoggerFactory.getLogger(YouTubeChatProvider.class);
    private final BrainRushProperties props;private final ObjectMapper json;private volatile HttpClient http;
    private final ExecutorService worker=Executors.newSingleThreadExecutor(Thread.ofPlatform().name("youtube-chat-").factory());
    private volatile boolean running;private volatile String status="DISCONNECTED";private volatile String accessToken;private volatile String pageToken;
    private volatile String selectedLiveChatId;
    private volatile Consumer<ChatMessage> consumer;
    public YouTubeChatProvider(BrainRushProperties props,ObjectMapper json){this.props=props;this.json=json;}
    public void setAccessToken(String token){this.accessToken=token;}
    public void selectLiveChat(String liveChatId){this.selectedLiveChatId=liveChatId;this.pageToken=null;}
    @Override public synchronized void start(Consumer<ChatMessage> consumer){this.consumer=consumer;if(running)return;running=true;worker.submit(()->pollLoop(consumer));}
    public synchronized void reconnect(){pageToken=null;status="RECONNECTING";if(!running&&consumer!=null){running=true;worker.submit(()->pollLoop(consumer));}}
    private void pollLoop(Consumer<ChatMessage> consumer){long wait=1000;int failures=0;while(running){
        try{
            String liveChatId=selectedLiveChatId==null||selectedLiveChatId.isBlank()?props.youtube().liveChatId():selectedLiveChatId;
            if(accessToken==null||accessToken.isBlank()||liveChatId==null||liveChatId.isBlank()){status="CONFIGURATION_REQUIRED";sleep(5000);continue;}
            String url="https://www.googleapis.com/youtube/v3/liveChat/messages?part=id,snippet,authorDetails&profileImageSize=96&maxResults=500&liveChatId="+enc(liveChatId)+(pageToken==null?"":"&pageToken="+enc(pageToken));
            var req=HttpRequest.newBuilder(URI.create(url)).header("Authorization","Bearer "+accessToken).timeout(Duration.ofSeconds(30)).GET().build();
            var res=http().send(req,HttpResponse.BodyHandlers.ofString());
            if(res.statusCode()==401){status="AUTH_EXPIRED";throw new IllegalStateException("YouTube token expired");}
            if(res.statusCode()==403||res.statusCode()==429){status="QUOTA_OR_PERMISSION_ERROR";throw new IllegalStateException("YouTube returned "+res.statusCode());}
            if(res.statusCode()/100!=2)throw new IllegalStateException("YouTube returned "+res.statusCode());
            JsonNode root=json.readTree(res.body());pageToken=root.path("nextPageToken").asText(pageToken);status="CONNECTED";failures=0;
            for(JsonNode item:root.path("items")){var snippet=item.path("snippet");if(!"textMessageEvent".equals(snippet.path("type").asText()))continue;var author=item.path("authorDetails");consumer.accept(new ChatMessage(item.path("id").asText(),"YOUTUBE",author.path("channelId").asText(snippet.path("authorChannelId").asText()),author.path("displayName").asText("Player"),author.path("profileImageUrl").asText(null),snippet.path("displayMessage").asText(),Instant.parse(snippet.path("publishedAt").asText())));}
            wait=Math.max(1000,root.path("pollingIntervalMillis").asLong(5000));sleep(wait);
        }catch(InterruptedException ex){Thread.currentThread().interrupt();return;}catch(Exception ex){failures++;status="RECONNECTING";long backoff=Math.min(60000,(1L<<Math.min(failures,6))*1000)+ThreadLocalRandom.current().nextLong(500);log.warn("YouTube chat reconnect in {} ms: {}",backoff,ex.getMessage());sleep(backoff);}
    }}
    private void sleep(long ms){try{Thread.sleep(ms);}catch(InterruptedException ex){Thread.currentThread().interrupt();running=false;}}
    private HttpClient http(){var client=http;if(client==null){synchronized(this){if(http==null)http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();client=http;}}return client;}
    private String enc(String value){return java.net.URLEncoder.encode(value,java.nio.charset.StandardCharsets.UTF_8);}
    @Override public void stop(){running=false;status="DISCONNECTED";pageToken=null;}
    @PreDestroy public void shutdown(){stop();worker.shutdownNow();}
    @Override public String status(){return status;} @Override public String providerName(){return "youtube-list-fallback";}
}
