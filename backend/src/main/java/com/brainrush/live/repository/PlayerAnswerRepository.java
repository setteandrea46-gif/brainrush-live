package com.brainrush.live.repository;
import com.brainrush.live.entity.PlayerAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PlayerAnswerRepository extends JpaRepository<PlayerAnswer,Long>{
    boolean existsByMessageId(String messageId); boolean existsByRoundIdAndPlayerId(Long roundId,Long playerId);
    boolean existsByRoundIdAndPlayerIdAndCorrectTrue(Long roundId,Long playerId);
    List<PlayerAnswer> findByRoundIdOrderByReceivedAtAsc(Long roundId); long countByRoundId(Long roundId);
}
