package com.brainrush.live.entity;

import com.brainrush.live.game.GameState;
import com.brainrush.live.game.GameMode;
import com.brainrush.live.game.SpecialEvent;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="game_round", uniqueConstraints=@UniqueConstraint(columnNames={"session_id","round_number"}))
public class GameRound {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="session_id") private GameSession session;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="question_id") private Question question;
    @Column(name="round_number", nullable=false) private int roundNumber;
    @Column(nullable=false) private String state;
    @Column(name="special_event", nullable=false) private String specialEvent;
    @Column(name="game_mode",nullable=false) private String gameMode;
    @Column(name="started_at", nullable=false) private Instant startedAt;
    @Column(name="answer_opened_at") private Instant answerOpenedAt;
    @Column(name="answer_closes_at") private Instant answerClosesAt;
    @Column(name="ended_at") private Instant endedAt;
    protected GameRound() {}
    public GameRound(GameSession session, Question question, int number, SpecialEvent event, Instant now) {
        this.session=session;this.question=question;this.roundNumber=number;this.specialEvent=event.name();this.gameMode=question.getGameMode().name();this.state=GameState.QUESTION.name();this.startedAt=now;
    }
    public Long getId(){return id;} public Question getQuestion(){return question;} public int getRoundNumber(){return roundNumber;}
    public GameState getState(){return GameState.valueOf(state);} public SpecialEvent getSpecialEvent(){return SpecialEvent.valueOf(specialEvent);}
    public GameMode getGameMode(){return GameMode.valueOf(gameMode);}
    public Instant getAnswerOpenedAt(){return answerOpenedAt;} public Instant getAnswerClosesAt(){return answerClosesAt;}
    public void transition(GameState next){state=next.name();}
    public void openAnswers(Instant opened, Instant closes){answerOpenedAt=opened;answerClosesAt=closes;}
    public void extendAnswers(long seconds){if(answerClosesAt!=null)answerClosesAt=answerClosesAt.plusSeconds(seconds);}
    public void specialEvent(SpecialEvent event){specialEvent=event.name();}
    public void end(Instant at){endedAt=at;}
}
