package com.brainrush.live.repository;
import com.brainrush.live.entity.MediaAsset;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface MediaAssetRepository extends JpaRepository<MediaAsset,Long>{Optional<MediaAsset> findByAssetKey(String key);long countByAssetTypeAndAvailabilityStatus(String type,String status);}
