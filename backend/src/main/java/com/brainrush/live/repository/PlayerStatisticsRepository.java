package com.brainrush.live.repository;
import com.brainrush.live.entity.PlayerStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PlayerStatisticsRepository extends JpaRepository<PlayerStatistics,Long>{
    Optional<PlayerStatistics> findByPlayerId(Long playerId); List<PlayerStatistics> findTop100ByOrderByTotalXpDesc();
    List<PlayerStatistics> findTop100ByPlayerSourceOrderByTotalXpDesc(String source);
}
