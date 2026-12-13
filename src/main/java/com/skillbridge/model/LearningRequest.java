package com.skillbridge.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="learning_requests")
public class LearningRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="skill_id") private Skill skill;
 @ManyToOne(optional=false) @JoinColumn(name="requester_id") private Student requester;
 @Column(length=1000) private String message;
 @Column(nullable=false) private String status="PENDING";
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Skill getSkill(){return skill;} public void setSkill(Skill v){skill=v;}
 public Student getRequester(){return requester;} public void setRequester(Student v){requester=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
