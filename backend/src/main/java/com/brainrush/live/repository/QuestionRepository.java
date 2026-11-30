package com.brainrush.live.repository;
import com.brainrush.live.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface QuestionRepository extends JpaRepository<Question,Long>{ List<Question> findTop25ByOrderByCreatedAtDesc(); }
