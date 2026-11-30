package com.brainrush.live.repository;
import com.brainrush.live.entity.ProcessedChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProcessedChatMessageRepository extends JpaRepository<ProcessedChatMessage,String>{}
