package com.brainrush.live.repository;
import com.brainrush.live.entity.FootballPlayer;import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;import java.util.*;
public interface FootballPlayerRepository extends JpaRepository<FootballPlayer,Long>{
    Optional<FootballPlayer> findByExternalId(String externalId);
    long countByVerifiedTrueAndEnabledTrue();
    long countByPhotoAssetIsNotNull();
    @Query("select p from FootballPlayer p where p.verified=true and p.enabled=true and exists(select c.id from CareerEntry c where c.player=p) order by p.id") List<FootballPlayer> findCareerEligible();
    @Query("select p from FootballPlayer p where p.verified=true and p.enabled=true and p.photoAsset is not null order by p.id") List<FootballPlayer> findPhotoEligible();
}
