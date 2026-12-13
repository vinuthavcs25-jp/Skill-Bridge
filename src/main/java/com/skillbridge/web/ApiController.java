package com.skillbridge.web;
import com.skillbridge.model.*;
import com.skillbridge.repo.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.*;

@RestController @RequestMapping("/api")
public class ApiController {
 private final StudentRepository students; private final SkillRepository skills; private final LearningRequestRepository requests;
 private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
 public ApiController(StudentRepository s,SkillRepository sk,LearningRequestRepository r){students=s;skills=sk;requests=r;}
 private Student current(HttpSession session){Object id=session.getAttribute("studentId"); if(id==null) throw new RuntimeException("Please log in first."); return students.findById((Long)id).orElseThrow();}
 private Map<String,Object> studentDto(Student s){return Map.of("id",s.getId(),"name",s.getName(),"email",s.getEmail(),"college",s.getCollege()==null?"":s.getCollege(),"bio",s.getBio()==null?"":s.getBio());}
 private Map<String,Object> skillDto(Skill s){Map<String,Object> m=new LinkedHashMap<>();m.put("id",s.getId());m.put("title",s.getTitle());m.put("category",s.getCategory());m.put("description",s.getDescription());m.put("level",s.getLevel());m.put("type",s.getType());m.put("studentId",s.getStudent().getId());m.put("studentName",s.getStudent().getName());m.put("college",s.getStudent().getCollege());return m;}
 private Map<String,Object> requestDto(LearningRequest r){return Map.of("id",r.getId(),"skillId",r.getSkill().getId(),"skillTitle",r.getSkill().getTitle(),"requesterId",r.getRequester().getId(),"requesterName",r.getRequester().getName(),"ownerId",r.getSkill().getStudent().getId(),"message",r.getMessage()==null?"":r.getMessage(),"status",r.getStatus(),"createdAt",r.getCreatedAt().toString());}
 @PostMapping("/auth/register") public ResponseEntity<?> register(@RequestBody Map<String,String> b,HttpSession session){
  String name=b.getOrDefault("name","").trim(),email=b.getOrDefault("email","").trim().toLowerCase(),pw=b.getOrDefault("password","");
  if(name.isBlank()||email.isBlank()||pw.length()<6)return ResponseEntity.badRequest().body(Map.of("error","Enter your name, email and a password of at least 6 characters."));
  if(students.existsByEmailIgnoreCase(email))return ResponseEntity.badRequest().body(Map.of("error","This email is already registered."));
  Student s=new Student();s.setName(name);s.setEmail(email);s.setPasswordHash(encoder.encode(pw));s.setCollege(b.getOrDefault("college",""));s.setBio("");students.save(s);session.setAttribute("studentId",s.getId());return ResponseEntity.ok(studentDto(s));
 }
 @PostMapping("/auth/login") public ResponseEntity<?> login(@RequestBody Map<String,String> b,HttpSession session){
  Student s=students.findByEmailIgnoreCase(b.getOrDefault("email","").trim()).orElse(null);
  if(s==null||!encoder.matches(b.getOrDefault("password",""),s.getPasswordHash()))return ResponseEntity.status(401).body(Map.of("error","Invalid email or password."));
  session.setAttribute("studentId",s.getId());return ResponseEntity.ok(studentDto(s));
 }
 @PostMapping("/auth/logout") public Map<String,String> logout(HttpSession session){session.invalidate();return Map.of("message","Logged out");}
 @GetMapping("/me") public Map<String,Object> me(HttpSession session){return studentDto(current(session));}
 @GetMapping("/skills") public List<Map<String,Object>> allSkills(@RequestParam(required=false) String q){List<Skill> list=(q==null||q.isBlank())?skills.findAll():skills.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(q,q);return list.stream().map(this::skillDto).toList();}
 @PostMapping("/skills") public Map<String,Object> addSkill(@RequestBody Map<String,String>b,HttpSession session){
  Student s=current(session);String title=b.getOrDefault("title","").trim(),category=b.getOrDefault("category","").trim();
  if(title.isBlank()||category.isBlank())throw new IllegalArgumentException("Skill title and category are required.");
  Skill x=new Skill();x.setTitle(title);x.setCategory(category);x.setDescription(b.getOrDefault("description",""));x.setLevel(b.getOrDefault("level","Beginner"));x.setType(b.getOrDefault("type","Offering"));x.setStudent(s);return skillDto(skills.save(x));
 }
 @DeleteMapping("/skills/{id}") public Map<String,String> deleteSkill(@PathVariable Long id,HttpSession session){Student s=current(session);Skill x=skills.findById(id).orElseThrow();if(!x.getStudent().getId().equals(s.getId()))throw new IllegalArgumentException("You can only remove your own listing.");skills.delete(x);return Map.of("message","Listing removed");}
 @GetMapping("/my-skills") public List<Map<String,Object>> mySkills(HttpSession session){return skills.findByStudentId(current(session).getId()).stream().map(this::skillDto).toList();}
 @PostMapping("/requests") public Map<String,Object> request(@RequestBody Map<String,String>b,HttpSession session){
  Student me=current(session);Skill skill=skills.findById(Long.valueOf(b.get("skillId"))).orElseThrow();if(skill.getStudent().getId().equals(me.getId()))throw new IllegalArgumentException("You cannot request your own listing.");
  LearningRequest r=new LearningRequest();r.setSkill(skill);r.setRequester(me);r.setMessage(b.getOrDefault("message",""));return requestDto(requests.save(r));
 }
 @GetMapping("/requests/sent") public List<Map<String,Object>> sent(HttpSession session){return requests.findByRequesterIdOrderByCreatedAtDesc(current(session).getId()).stream().map(this::requestDto).toList();}
 @GetMapping("/requests/received") public List<Map<String,Object>> received(HttpSession session){return requests.findBySkillStudentIdOrderByCreatedAtDesc(current(session).getId()).stream().map(this::requestDto).toList();}
 @PatchMapping("/requests/{id}") public Map<String,Object> updateRequest(@PathVariable Long id,@RequestBody Map<String,String>b,HttpSession session){
  Student me=current(session);LearningRequest r=requests.findById(id).orElseThrow();if(!r.getSkill().getStudent().getId().equals(me.getId()))throw new IllegalArgumentException("Not allowed.");
  String status=b.getOrDefault("status","");if(!List.of("ACCEPTED","REJECTED").contains(status))throw new IllegalArgumentException("Invalid status.");r.setStatus(status);return requestDto(requests.save(r));
 }
 @ExceptionHandler(Exception.class) public ResponseEntity<?> error(Exception e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()==null?"Something went wrong":e.getMessage()));}
}
