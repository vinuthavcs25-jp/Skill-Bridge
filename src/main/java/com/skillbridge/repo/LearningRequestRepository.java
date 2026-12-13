package com.skillbridge.repo;
import com.skillbridge.model.LearningRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LearningRequestRepository extends JpaRepository<LearningRequest,Long>{
 List<LearningRequest> findByRequesterIdOrderByCreatedAtDesc(Long id);
 List<LearningRequest> findBySkillStudentIdOrderByCreatedAtDesc(Long id);
}
