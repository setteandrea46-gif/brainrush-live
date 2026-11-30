package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="country")
public class Country {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true) private String iso2;
    private String iso3;
    @Column(name="name_en",nullable=false) private String nameEn;
    @Column(name="name_it",nullable=false) private String nameIt;
    @Column(name="alternative_names_json",nullable=false,length=4096) private String alternativeNamesJson;
    @Column(nullable=false) private String continent;
    @Column(nullable=false) private String capital;
    @Column(nullable=false) private String difficulty;
    @Column(name="flag_asset_path",nullable=false) private String flagAssetPath;
    @Column(name="source_name",nullable=false) private String sourceName;
    @Column(name="source_url",nullable=false) private String sourceUrl;
    @Column(name="asset_source_url",nullable=false) private String assetSourceUrl;
    @Column(name="asset_license",nullable=false) private String assetLicense;
    @Column(nullable=false) private boolean active;
    @Column(name="last_verified_at",nullable=false) private Instant lastVerifiedAt;
    protected Country(){}
    public Country(String iso2,String iso3,String nameEn,String nameIt,String alternatives,String continent,String capital,String difficulty,String flagPath,String sourceName,String sourceUrl,String assetSourceUrl,String license,Instant verified){
        this.iso2=iso2;this.iso3=iso3;this.nameEn=nameEn;this.nameIt=nameIt;this.alternativeNamesJson=alternatives;this.continent=continent;this.capital=capital;this.difficulty=difficulty;this.flagAssetPath=flagPath;this.sourceName=sourceName;this.sourceUrl=sourceUrl;this.assetSourceUrl=assetSourceUrl;this.assetLicense=license;this.lastVerifiedAt=verified;this.active=true;
    }
    public Long getId(){return id;} public String getIso2(){return iso2;} public String getIso3(){return iso3;} public String getNameEn(){return nameEn;} public String getNameIt(){return nameIt;}
    public String getAlternativeNamesJson(){return alternativeNamesJson;} public String getContinent(){return continent;} public String getCapital(){return capital;} public String getDifficulty(){return difficulty;}
    public String getFlagAssetPath(){return flagAssetPath;} public String getSourceName(){return sourceName;} public String getSourceUrl(){return sourceUrl;} public boolean isActive(){return active;}
}
