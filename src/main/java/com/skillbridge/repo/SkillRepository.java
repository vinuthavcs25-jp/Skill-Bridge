package com.skillbridge.repo;
import com.skillbridge.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SkillRepository extends JpaRepository<Skill,Long>{
 List<Skill> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title,String category);
 List<Skill> findByStudentId(Long studentId);
}
