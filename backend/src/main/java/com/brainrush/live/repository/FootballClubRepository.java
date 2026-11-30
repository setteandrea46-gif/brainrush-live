package com.brainrush.live.repository;
import com.brainrush.live.entity.FootballClub;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface FootballClubRepository extends JpaRepository<FootballClub,Long>{Optional<FootballClub> findByExternalId(String externalId);long countByVerifiedTrueAndEnabledTrue();long countByCrestAssetIsNotNull();List<FootballClub> findByVerifiedTrueAndEnabledTrueAndCrestAssetIsNotNull();}
