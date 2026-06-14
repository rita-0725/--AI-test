package com.hr.controller;

import com.hr.dto.request.ApplyRequest;
import com.hr.entity.JobApplication;
import com.hr.entity.PersonalUser;
import com.hr.entity.User;
import com.hr.repository.PersonalUserRepository;
import com.hr.repository.ResumeRepository;
import com.hr.repository.JobRepository;
import com.hr.service.ApplicationService;
import com.hr.service.AuthService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private PersonalUserRepository personalUserRepository;
    
    @Autowired
    private ResumeRepository resumeRepository;
    
    @Autowired
    private JobRepository jobRepository;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> apply(@Valid @RequestBody ApplyRequest request) {
        User currentUser = authService.getCurrentUser();
        
        // 检查用户类型
        if (!User.Role.PERSONAL.equals(currentUser.getRole())) {
            throw new RuntimeException("只有个人用户才能申请职位");
        }
        
        Long userId = currentUser.getId();
        
        Long resumeId = request.getResumeId();
        if (resumeId == null) {
            resumeId = resumeRepository.findByUserIdAndIsDefault(userId, 1)
                    .map(resume -> resume.getId())
                    .orElseThrow(() -> new RuntimeException("请先创建简历"));
        }
        
        Long enterpriseId = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new RuntimeException("职位不存在"))
                .getEnterpriseId();
        
        JobApplication application = applicationService.apply(request, userId, resumeId, enterpriseId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "申请成功");
        response.put("application", application);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<JobApplication>> getApplications() {
        User currentUser = authService.getCurrentUser();
        
        List<JobApplication> applications;
        if (User.Role.PERSONAL.equals(currentUser.getRole())) {
            applications = applicationService.getApplicationsByUser(currentUser.getId());
        } else if (User.Role.ENTERPRISE.equals(currentUser.getRole())) {
            applications = applicationService.getApplicationsByEnterprise(currentUser.getId());
        } else {
            throw new RuntimeException("无权限访问");
        }
        
        return ResponseEntity.ok(applications);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<JobApplication> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        User currentUser = authService.getCurrentUser();
        
        if (!User.Role.ENTERPRISE.equals(currentUser.getRole())) {
            throw new RuntimeException("无权限操作");
        }
        
        String status = request.get("status");
        JobApplication application = applicationService.updateStatus(id, status);
        
        return ResponseEntity.ok(application);
    }
}
