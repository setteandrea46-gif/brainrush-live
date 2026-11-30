package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="football_club")
public class FootballClub {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="external_id",nullable=false,unique=true) private String externalId;
    @Column(name="official_name",nullable=false) private String officialName;
    @Column(name="short_name",nullable=false) private String shortName;
    @Column(name="alternative_names_json",nullable=false) private String alternativeNamesJson;
    private String country;private String league;@Column(nullable=false) private String difficulty;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="crest_asset_id") private MediaAsset crestAsset;
    @Column(name="source_name",nullable=false) private String sourceName;
    @Column(name="source_url",nullable=false) private String sourceUrl;
    @Column(nullable=false) private boolean verified;@Column(nullable=false) private boolean enabled;
    @Column(name="last_verified_at",nullable=false) private Instant lastVerifiedAt;
    protected FootballClub(){}
    public FootballClub(String externalId,String officialName,String shortName,String alternativeNamesJson,String country,String league,String difficulty,String sourceName,String sourceUrl,boolean verified,boolean enabled,Instant lastVerifiedAt){this.externalId=externalId;this.officialName=officialName;this.shortName=shortName;this.alternativeNamesJson=alternativeNamesJson;this.country=country;this.league=league;this.difficulty=difficulty;this.sourceName=sourceName;this.sourceUrl=sourceUrl;this.verified=verified;this.enabled=enabled;this.lastVerifiedAt=lastVerifiedAt;}
    public void setCrestAsset(MediaAsset crestAsset){this.crestAsset=crestAsset;}
    public Long getId(){return id;} public String getExternalId(){return externalId;} public String getOfficialName(){return officialName;} public String getShortName(){return shortName;} public String getAlternativeNamesJson(){return alternativeNamesJson;}
    public String getCountry(){return country;} public String getLeague(){return league;} public String getDifficulty(){return difficulty;} public MediaAsset getCrestAsset(){return crestAsset;} public String getSourceUrl(){return sourceUrl;} public boolean isVerified(){return verified;} public boolean isEnabled(){return enabled;}
}
