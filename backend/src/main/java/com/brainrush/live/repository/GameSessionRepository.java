package com.brainrush.live.repository;
import com.brainrush.live.entity.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface GameSessionRepository extends JpaRepository<GameSession,Long>{ Optional<GameSession> findFirstByStatusInOrderByStartedAtDesc(Iterable<String> statuses); }
