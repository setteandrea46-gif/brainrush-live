package com.brainrush.live.repository;
import com.brainrush.live.entity.ContentUsageHistory;import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;import java.util.*;
public interface ContentUsageHistoryRepository extends JpaRepository<ContentUsageHistory,Long>{
    @Query(value="select content_id from content_usage_history order by used_at desc limit :limit",nativeQuery=true) List<String> recentContentIds(@Param("limit") int limit);
}
