package com.brainrush.live.youtube;

import com.brainrush.live.config.BrainRushProperties;import com.brainrush.live.youtube.OAuthTokenStore.TokenBundle;
import com.fasterxml.jackson.databind.*;import org.springframework.scheduling.annotation.Scheduled;import org.springframework.stereotype.Service;
import java.net.*;import java.net.http.*;import java.nio.charset.StandardCharsets;import java.time.*;import java.util.*;import java.util.concurrent.ConcurrentHashMap;

@Service
public class YouTubeOAuthService {
    private static final String AUTH="https://accounts.google.com/o/oauth2/v2/auth",TOKEN="https://oauth2.googleapis.com/token",API="https://www.googleapis.com/youtube/v3";
    private final BrainRushProperties props;private final OAuthTokenStore store;private final YouTubeChatProvider provider;private final ObjectMapper json;
    private volatile HttpClient http;private final Map<String,Instant> states=new ConcurrentHashMap<>();
    public YouTubeOAuthService(BrainRushProperties props,OAuthTokenStore store,YouTubeChatProvider provider,ObjectMapper json){this.props=props;this.store=store;this.provider=provider;this.json=json;store.load().ifPresent(t->provider.setAccessToken(t.accessToken()));}
    public String authorizationUrl(){requireConfigured();String state=UUID.randomUUID().toString();states.put(state,Instant.now().plusSeconds(600));return AUTH+"?client_id="+enc(props.youtube().clientId())+"&redirect_uri="+enc(props.youtube().redirectUri())+"&response_type=code&scope="+enc("https://www.googleapis.com/auth/youtube.readonly")+"&access_type=offline&prompt=consent&state="+enc(state);}
    public void exchange(String code,String state){if(state==null||!states.containsKey(state)||Instant.now().isAfter(states.remove(state)))throw new IllegalArgumentException("Invalid or expired OAuth state");var body=form(Map.of("code",code,"client_id",props.youtube().clientId(),"client_secret",props.youtube().clientSecret(),"redirect_uri",props.youtube().redirectUri(),"grant_type","authorization_code"));saveToken(postToken(body),null);}
    @Scheduled(fixedDelay=60000)
    public void refreshIfNeeded(){store.load().filter(t->t.refreshToken()!=null&&Instant.now().getEpochSecond()>t.expiresAtEpochSeconds()-120).ifPresent(t->{var body=form(Map.of("client_id",props.youtube().clientId(),"client_secret",props.youtube().clientSecret(),"refresh_token",t.refreshToken(),"grant_type","refresh_token"));saveToken(postToken(body),t.refreshToken());});}
    public List<Broadcast> broadcasts(){var token=validAccessToken();try{String uri=API+"/liveBroadcasts?part=id,snippet,status&broadcastStatus=active&mine=true&maxResults=50";var res=http().send(HttpRequest.newBuilder(URI.create(uri)).header("Authorization","Bearer "+token).GET().build(),HttpResponse.BodyHandlers.ofString());if(res.statusCode()/100!=2)throw new IllegalStateException("YouTube returned "+res.statusCode());var root=json.readTree(res.body());var result=new ArrayList<Broadcast>();for(var item:root.path("items")){result.add(new Broadcast(item.path("id").asText(),item.path("snippet").path("title").asText(),item.path("snippet").path("liveChatId").asText(),item.path("status").path("lifeCycleStatus").asText()));}return result;}catch(Exception ex){throw new IllegalStateException("Could not load active YouTube broadcasts",ex);}}
    public void select(String liveChatId){if(liveChatId==null||liveChatId.isBlank())throw new IllegalArgumentException("liveChatId required");provider.selectLiveChat(liveChatId);provider.setAccessToken(validAccessToken());}
    public void reconnect(){provider.setAccessToken(validAccessToken());provider.reconnect();}
    public Map<String,Object> status(){return Map.of("configured",configured(),"authorized",store.load().isPresent(),"chatProvider",provider.providerName(),"connection",provider.status());}
    public void disconnect(){provider.stop();store.clear();}
    private JsonNode postToken(String body){try{var req=HttpRequest.newBuilder(URI.create(TOKEN)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();var res=http().send(req,HttpResponse.BodyHandlers.ofString());if(res.statusCode()/100!=2)throw new IllegalStateException("OAuth token endpoint returned "+res.statusCode());return json.readTree(res.body());}catch(Exception ex){throw new IllegalStateException("OAuth token exchange failed",ex);}}
    private void saveToken(JsonNode node,String fallbackRefresh){String access=node.path("access_token").asText();String refresh=node.path("refresh_token").asText(fallbackRefresh);long expires=Instant.now().getEpochSecond()+node.path("expires_in").asLong(3600);var token=new TokenBundle(access,refresh,expires);store.save(token);provider.setAccessToken(access);}
    private String validAccessToken(){var token=store.load().orElseThrow(()->new IllegalStateException("YouTube authorization required"));if(Instant.now().getEpochSecond()>token.expiresAtEpochSeconds()-60)refreshIfNeeded();return store.load().orElseThrow().accessToken();}
    private boolean configured(){return props.youtube().clientId()!=null&&!props.youtube().clientId().isBlank()&&props.youtube().clientSecret()!=null&&!props.youtube().clientSecret().isBlank();}
    private void requireConfigured(){if(!configured())throw new IllegalStateException("YOUTUBE_CLIENT_ID and YOUTUBE_CLIENT_SECRET are required");}
    private String form(Map<String,String> values){return values.entrySet().stream().map(e->enc(e.getKey())+"="+enc(e.getValue())).reduce((a,b)->a+"&"+b).orElse("");}
    private String enc(String value){return URLEncoder.encode(value,StandardCharsets.UTF_8);}
    private HttpClient http(){var client=http;if(client==null){synchronized(this){if(http==null)http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();client=http;}}return client;}
    public record Broadcast(String id,String title,String liveChatId,String status){}
}
