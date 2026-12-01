package com.brainrush.live.service;
import com.brainrush.live.config.BrainRushProperties;import com.brainrush.live.repository.LivePlatformConfigRepository;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class LivePlatformService{
 public enum Platform{TIKTOK,YOUTUBE,DEMO}
 private final LivePlatformConfigRepository repository;private final BrainRushProperties props;
 public LivePlatformService(LivePlatformConfigRepository repository,BrainRushProperties props){this.repository=repository;this.props=props;}
 public Platform current(){if("DEMO".equalsIgnoreCase(props.mode()))return Platform.DEMO;try{return Platform.valueOf(repository.findById(1L).orElseThrow().getPlatform());}catch(Exception e){return Platform.TIKTOK;}}
 @Transactional public Platform select(Platform platform){if(platform==null)platform=Platform.TIKTOK;var row=repository.findById(1L).orElseThrow();row.select(platform.name());repository.save(row);return current();}
 public String source(){return current().name();}
}
