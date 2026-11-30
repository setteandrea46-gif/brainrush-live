package com.brainrush.live.game;

public enum GameMode {
    MATH_CHALLENGE,
    GUESS_THE_FLAG,
    GUESS_THE_CAREER,
    GUESS_THE_PLAYER,
    GUESS_THE_CLUB;

    public boolean football(){
        return this==GUESS_THE_CAREER||this==GUESS_THE_PLAYER||this==GUESS_THE_CLUB;
    }
}
