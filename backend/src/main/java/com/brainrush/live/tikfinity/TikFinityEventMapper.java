package com.brainrush.live.tikfinity;
import com.brainrush.live.dto.ChatMessage;import com.fasterxml.jackson.databind.JsonNode;import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;import java.time.Instant;import java.util.*;
@Component public class TikFinityEventMapper{
 public Optional<ChatMessage> map(JsonNode root){
  if(root==null||!"chat".equalsIgnoreCase(root.path("event").asText()))return Optional.empty();JsonNode d=root.path("data"),u=d.path("user");
  String text=first(d,"comment","content");String userId=first(d,"userId");if(userId.isBlank())userId=first(u,"userId","id");
  String username=first(d,"uniqueId","username");if(username.isBlank())username=first(u,"uniqueId","displayId");
  String display=first(d,"nickname","displayName");if(display.isBlank())display=first(u,"nickname","nickName");if(display.isBlank())display=username;
  String image=first(d,"profilePictureUrl");if(image.isBlank())image=first(u,"profilePictureUrl");if(image.isBlank())image=u.path("avatarThumb").path("urlList").path(0).asText("");
  String id=first(d,"msgId","messageId","messageUuid");if(id.isBlank())id=first(d.path("common"),"msgId");
  Instant at=parse(first(d,"createTime","timestamp"));if(at==null)at=Instant.now();
  if(text.isBlank()||userId.isBlank()&&username.isBlank())return Optional.empty();if(userId.isBlank())userId=username.toLowerCase(Locale.ROOT);
  if(id.isBlank())id="tikfinity-"+UUID.nameUUIDFromBytes((userId+"|"+at.toEpochMilli()+"|"+text).getBytes(StandardCharsets.UTF_8));
  return Optional.of(new ChatMessage(id,"TIKTOK",userId,display,image.isBlank()?null:image,text,at));
 }
 private String first(JsonNode n,String...names){for(String name:names){String v=n.path(name).asText("");if(!v.isBlank())return v;}return "";}
 private Instant parse(String raw){try{if(raw==null||raw.isBlank())return null;long value=Long.parseLong(raw);return Instant.ofEpochMilli(value<10_000_000_000L?value*1000:value);}catch(Exception e){try{return Instant.parse(raw);}catch(Exception ignored){return null;}}}
}
