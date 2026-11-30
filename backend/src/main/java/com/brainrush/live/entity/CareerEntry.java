package com.brainrush.live.entity;

import jakarta.persistence.*;

@Entity @Table(name="career_entry",uniqueConstraints=@UniqueConstraint(columnNames={"player_id","sequence_number"}))
public class CareerEntry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="player_id") private FootballPlayer player;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="club_id") private FootballClub club;
    @Column(name="start_year") private Integer startYear;@Column(name="end_year") private Integer endYear;
    @Column(name="start_season") private String startSeason;@Column(name="end_season") private String endSeason;
    @Column(name="sequence_number",nullable=false) private int sequenceNumber;
    @Column(nullable=false) private boolean loan;@Column(name="reserve_team",nullable=false) private boolean reserveTeam;
    private Integer appearances;private Integer goals;
    @Column(name="source_name",nullable=false) private String sourceName;@Column(name="source_url",nullable=false) private String sourceUrl;
    @Column(name="verification_status",nullable=false) private String verificationStatus;
    protected CareerEntry(){}
    public CareerEntry(FootballPlayer player,FootballClub club,Integer startYear,Integer endYear,String startSeason,String endSeason,int sequenceNumber,boolean loan,boolean reserveTeam,Integer appearances,Integer goals,String sourceName,String sourceUrl,String verificationStatus){this.player=player;this.club=club;this.startYear=startYear;this.endYear=endYear;this.startSeason=startSeason;this.endSeason=endSeason;this.sequenceNumber=sequenceNumber;this.loan=loan;this.reserveTeam=reserveTeam;this.appearances=appearances;this.goals=goals;this.sourceName=sourceName;this.sourceUrl=sourceUrl;this.verificationStatus=verificationStatus;}
    public Long getId(){return id;} public FootballPlayer getPlayer(){return player;} public FootballClub getClub(){return club;} public Integer getStartYear(){return startYear;} public Integer getEndYear(){return endYear;}
    public String getStartSeason(){return startSeason;} public String getEndSeason(){return endSeason;} public int getSequenceNumber(){return sequenceNumber;} public boolean isLoan(){return loan;} public boolean isReserveTeam(){return reserveTeam;}
    public Integer getAppearances(){return appearances;} public Integer getGoals(){return goals;} public String getVerificationStatus(){return verificationStatus;}
}
