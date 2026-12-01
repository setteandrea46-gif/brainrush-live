package com.brainrush.live.dto;
public record OverlaySettings(boolean showTopThree,boolean showLastWinner,boolean showBonus,boolean showAnswerCount,int safeAreaTop,int safeAreaBottom,boolean muted,double masterVolume,double effectsVolume){
    public static OverlaySettings defaults(){return new OverlaySettings(true,true,true,true,80,120,false,.8,.85);}
    public static OverlaySettings tikTokSafe(){return new OverlaySettings(true,true,true,true,120,260,false,.8,.85);}
}
