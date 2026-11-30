package com.brainrush.live.repository;
import com.brainrush.live.entity.GameRound;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface GameRoundRepository extends JpaRepository<GameRound,Long>{ Optional<GameRound> findFirstBySessionIdOrderByRoundNumberDesc(Long sessionId); }
