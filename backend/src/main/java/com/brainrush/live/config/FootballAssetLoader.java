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
public class FootballAssetLoader {
    private static final Logger log=LoggerFactory.getLogger(FootballAssetLoader.class);
    private final FootballClubRepository clubs;private final MediaAssetRepository assets;private final ObjectMapper json;
    public FootballAssetLoader(FootballClubRepository clubs,MediaAssetRepository assets,ObjectMapper json){this.clubs=clubs;this.assets=assets;this.json=json;}
    @EventListener(ApplicationReadyEvent.class) @Order(30) @Transactional
    public void load(){
        var resource=new ClassPathResource("data/club-assets.json");if(!resource.exists())return;
        try(var input=resource.getInputStream()){
            int linked=0;for(var row:json.readValue(input,AssetSeed[].class)){var club=clubs.findByExternalId(row.externalId).orElseGet(()->clubs.save(new com.brainrush.live.entity.FootballClub(row.externalId,row.clubName,row.clubName,"[]",row.country,row.league,"HARD","OpenFootballBase Data 1.26.0",row.sourceUrl==null?row.attributionUrl:row.sourceUrl,true,true,Instant.now())));var asset=assets.findByAssetKey(row.assetKey).orElseGet(()->assets.save(new MediaAsset(row.assetKey,"CLUB_CREST",row.localPath,row.originalUrl,null,row.license,row.attributionUrl,row.format,null,null,row.sha256,"AVAILABLE",Instant.now())));club.setCrestAsset(asset);clubs.save(club);linked++;}
            log.info("Linked {} licensed local club crests",linked);
        }catch(Exception ex){throw new IllegalStateException("Cannot load football asset metadata",ex);}
    }
    public static final class AssetSeed {public String assetKey,externalId,clubName,country,league,sourceUrl,localPath,originalUrl,attributionUrl,license,format,sha256;public boolean available;}
}
