package com.brainrush.live.service;
import com.brainrush.live.entity.GameRuntimeSettings;import com.brainrush.live.game.Difficulty;import com.brainrush.live.repository.GameRuntimeSettingsRepository;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class RuntimeSettingsService{
 private final GameRuntimeSettingsRepository repository;public RuntimeSettingsService(GameRuntimeSettingsRepository repository){this.repository=repository;}
 public GameRuntimeSettings current(){return repository.findById(1L).orElseThrow();}
 @Transactional public GameRuntimeSettings update(Update u){var s=current();s.update(u.countdownSeconds,u.revealSeconds,u.graceSeconds,u.firstPoints,u.secondPoints,u.thirdPoints,u.otherPoints,u.leaderboardSize,u.showWrongAnswers,u.showProfileImages,u.audioEnabled,u.difficulty);return repository.save(s);}
 public record Update(int countdownSeconds,int revealSeconds,int graceSeconds,int firstPoints,int secondPoints,int thirdPoints,int otherPoints,int leaderboardSize,boolean showWrongAnswers,boolean showProfileImages,boolean audioEnabled,Difficulty difficulty){}
}
