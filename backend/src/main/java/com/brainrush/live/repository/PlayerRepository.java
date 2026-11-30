package com.brainrush.live.repository;
import com.brainrush.live.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PlayerRepository extends JpaRepository<Player,Long>{ Optional<Player> findByExternalIdAndSource(String externalId,String source); }
