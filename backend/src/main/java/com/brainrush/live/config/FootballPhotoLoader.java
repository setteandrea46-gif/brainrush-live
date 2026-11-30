package com.brainrush.live.config;

import com.brainrush.live.entity.MediaAsset;
import com.brainrush.live.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
public class FootballPhotoLoader {
    private static final Logger log=LoggerFactory.getLogger(FootballPhotoLoader.class);
    private final FootballPlayerRepository players;private final MediaAssetRepository assets;private final ObjectMapper json;
    public FootballPhotoLoader(FootballPlayerRepository players,MediaAssetRepository assets,ObjectMapper json){this.players=players;this.assets=assets;this.json=json;}
    @EventListener(ApplicationReadyEvent.class) @Order(40) @Transactional
    public void load(){var resource=new ClassPathResource("data/player-assets.json");if(!resource.exists())return;try(var input=resource.getInputStream()){int linked=0;for(var row:json.readValue(input,PhotoSeed[].class)){var player=players.findByExternalId(row.externalId).orElse(null);if(player==null)continue;var asset=assets.findByAssetKey(row.assetKey).orElseGet(()->assets.save(new MediaAsset(row.assetKey,"PLAYER_PHOTO",row.localPath,row.originalUrl,row.author,row.license,row.attribution,row.format,null,null,row.sha256,"AVAILABLE",Instant.now())));player.setPhotoAsset(asset);players.save(player);linked++;}log.info("Linked {} licensed local player photos",linked);}catch(Exception ex){throw new IllegalStateException("Cannot load player photo metadata",ex);}}
    public static final class PhotoSeed {public String assetKey,externalId,displayName,localPath,originalUrl,author,license,attribution,format,sha256;public boolean available;}
}
