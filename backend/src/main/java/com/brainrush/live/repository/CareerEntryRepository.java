package com.brainrush.live.repository;
import com.brainrush.live.entity.CareerEntry;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface CareerEntryRepository extends JpaRepository<CareerEntry,Long>{List<CareerEntry> findByPlayerIdOrderBySequenceNumberAsc(Long playerId);long countByVerificationStatus(String status);}
