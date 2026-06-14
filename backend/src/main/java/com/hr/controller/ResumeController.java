package com.hr.controller;

import com.hr.entity.Resume;
import com.hr.entity.User;
import com.hr.repository.ResumeRepository;
import com.hr.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<List<Resume>> getResumes() {
        User currentUser = authService.getCurrentUser();
        List<Resume> resumes = resumeRepository.findByUserId(currentUser.getId());
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resume> getResumeDetail(@PathVariable Long id) {
        User currentUser = authService.getCurrentUser();
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        if (!resume.getUserId().equals(currentUser.getId()) && !User.Role.ADMIN.equals(currentUser.getRole())) {
            throw new RuntimeException("无权限查看该简历");
        }

        return ResponseEntity.ok(resume);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createResume(@RequestBody Resume resume) {
        User currentUser = authService.getCurrentUser();
        if (!User.Role.PERSONAL.equals(currentUser.getRole())) {
            throw new RuntimeException("只有个人用户才能创建简历");
        }

        resume.setUserId(currentUser.getId());
        if (resume.getIsDefault() == null) {
            resume.setIsDefault(0);
        }
        Resume saved = resumeRepository.save(resume);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "简历创建成功");
        response.put("resume", saved);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateResume(@PathVariable Long id, @RequestBody Resume resume) {
        User currentUser = authService.getCurrentUser();
        Resume existing = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        if (!existing.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权限修改该简历");
        }

        existing.setTitle(resume.getTitle());
        existing.setRealName(resume.getRealName());
        existing.setPhone(resume.getPhone());
        existing.setEmail(resume.getEmail());
        existing.setGender(resume.getGender());
        existing.setEducation(resume.getEducation());
        existing.setSchool(resume.getSchool());
        existing.setMajor(resume.getMajor());
        existing.setAddress(resume.getAddress());
        existing.setWorkExperience(resume.getWorkExperience());
        existing.setProjectExperience(resume.getProjectExperience());
        existing.setSkills(resume.getSkills());
        existing.setSelfIntroduction(resume.getSelfIntroduction());
        existing.setIsDefault(resume.getIsDefault());

        Resume saved = resumeRepository.save(existing);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "简历更新成功");
        response.put("resume", saved);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteResume(@PathVariable Long id) {
        User currentUser = authService.getCurrentUser();
        Resume existing = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("简历不存在"));

        if (!existing.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权限删除该简历");
        }

        resumeRepository.delete(existing);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "简历删除成功");
        return ResponseEntity.ok(response);
    }
}