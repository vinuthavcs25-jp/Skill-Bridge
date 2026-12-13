package com.skillbridge.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="skills")
public class Skill {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(nullable=false) private String category;
 @Column(length=1500) private String description;
 private String level;
 private String type;
 @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getLevel(){return level;} public void setLevel(String v){level=v;}
 public String getType(){return type;} public void setType(String v){type=v;}
 public Student getStudent(){return student;} public void setStudent(Student v){student=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
