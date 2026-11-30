package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="media_asset")
public class MediaAsset {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="asset_key",nullable=false,unique=true) private String assetKey;
    @Column(name="asset_type",nullable=false) private String assetType;
    @Column(name="local_path",nullable=false) private String localPath;
    @Column(name="original_url") private String originalUrl;
    private String author;@Column(nullable=false) private String license;private String attribution;
    @Column(nullable=false) private String format;private Integer width;private Integer height;private String sha256;
    @Column(name="availability_status",nullable=false) private String availabilityStatus;
    @Column(name="last_checked_at",nullable=false) private Instant lastCheckedAt;
    protected MediaAsset(){}
    public MediaAsset(String assetKey,String assetType,String localPath,String originalUrl,String author,String license,String attribution,String format,Integer width,Integer height,String sha256,String availabilityStatus,Instant lastCheckedAt){this.assetKey=assetKey;this.assetType=assetType;this.localPath=localPath;this.originalUrl=originalUrl;this.author=author;this.license=license;this.attribution=attribution;this.format=format;this.width=width;this.height=height;this.sha256=sha256;this.availabilityStatus=availabilityStatus;this.lastCheckedAt=lastCheckedAt;}
    public Long getId(){return id;} public String getAssetKey(){return assetKey;} public String getLocalPath(){return localPath;} public String getLicense(){return license;} public String getAvailabilityStatus(){return availabilityStatus;}
}
