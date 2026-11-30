package com.brainrush.live.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity @Table(name="football_player")
public class FootballPlayer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="external_id",nullable=false,unique=true) private String externalId;
    @Column(name="full_name",nullable=false) private String fullName;
    @Column(name="display_name",nullable=false) private String displayName;
    private String surname;
    @Column(name="nicknames_json",nullable=false) private String nicknamesJson;
    @Column(name="alternative_answers_json",nullable=false) private String alternativeAnswersJson;
    @Column(name="birth_date") private LocalDate birthDate;
    private String nationality;private String position;
    @Column(name="active_player",nullable=false) private boolean activePlayer;
    @Column(nullable=false) private boolean legend;
    @Column(nullable=false) private String difficulty;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="photo_asset_id") private MediaAsset photoAsset;
    @Column(name="source_name",nullable=false) private String sourceName;
    @Column(name="source_url",nullable=false) private String sourceUrl;
    @Column(nullable=false) private boolean verified;@Column(nullable=false) private boolean enabled;
    @Column(name="last_verified_at",nullable=false) private Instant lastVerifiedAt;
    protected FootballPlayer(){}
    public FootballPlayer(String externalId,String fullName,String displayName,String surname,String nicknamesJson,String alternativeAnswersJson,LocalDate birthDate,String nationality,String position,boolean activePlayer,boolean legend,String difficulty,String sourceName,String sourceUrl,boolean verified,boolean enabled,Instant lastVerifiedAt){
        this.externalId=externalId;this.fullName=fullName;this.displayName=displayName;this.surname=surname;this.nicknamesJson=nicknamesJson;this.alternativeAnswersJson=alternativeAnswersJson;this.birthDate=birthDate;this.nationality=nationality;this.position=position;this.activePlayer=activePlayer;this.legend=legend;this.difficulty=difficulty;this.sourceName=sourceName;this.sourceUrl=sourceUrl;this.verified=verified;this.enabled=enabled;this.lastVerifiedAt=lastVerifiedAt;
    }
    public void setPhotoAsset(MediaAsset photoAsset){this.photoAsset=photoAsset;}
    public Long getId(){return id;} public String getExternalId(){return externalId;} public String getFullName(){return fullName;} public String getDisplayName(){return displayName;} public String getSurname(){return surname;}
    public String getNicknamesJson(){return nicknamesJson;} public String getAlternativeAnswersJson(){return alternativeAnswersJson;} public String getNationality(){return nationality;} public String getPosition(){return position;}
    public boolean isActivePlayer(){return activePlayer;} public boolean isLegend(){return legend;} public String getDifficulty(){return difficulty;} public MediaAsset getPhotoAsset(){return photoAsset;} public String getSourceUrl(){return sourceUrl;} public boolean isVerified(){return verified;} public boolean isEnabled(){return enabled;}
}
