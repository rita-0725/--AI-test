package com.hr.controller;

import com.hr.entity.Enterprise;
import com.hr.entity.Job;
import com.hr.entity.User;
import com.hr.repository.EnterpriseRepository;
import com.hr.repository.JobRepository;
import com.hr.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private EnterpriseRepository enterpriseRepository;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category) {
        List<Job> jobs = jobRepository.findByStatus(1);

        if (keyword != null && !keyword.isEmpty()) {
            jobs = jobs.stream()
                    .filter(j -> j.getTitle().contains(keyword))
                    .collect(Collectors.toList());
        }
        if (location != null && !location.isEmpty()) {
            jobs = jobs.stream()
                    .filter(j -> location.equals(j.getLocation()))
                    .collect(Collectors.toList());
        }
        if (category != null && !category.isEmpty()) {
            jobs = jobs.stream()
                    .filter(j -> category.equals(j.getCategory()))
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> result = jobs.stream().map(job -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", job.getId());
            map.put("title", job.getTitle());
            map.put("enterpriseId", job.getEnterpriseId());
            map.put("category", job.getCategory());
            map.put("location", job.getLocation());
            map.put("salary_min", job.getSalaryMin());
            map.put("salary_max", job.getSalaryMax());
            map.put("education", job.getEducation());
            map.put("experience", job.getExperience());
            map.put("description", job.getDescription());
            map.put("requirements", job.getRequirements());
            map.put("jobType", job.getJobType());
            map.put("status", job.getStatus());
            map.put("createdAt", job.getCreatedAt());

            Enterprise enterprise = enterpriseRepository.findById(job.getEnterpriseId()).orElse(null);
            map.put("company", enterprise != null ? enterprise.getCompanyName() : "未知公司");

            return map;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("data", result);
        response.put("total", result.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getJobDetail(@PathVariable Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        Map<String, Object> map = new HashMap<>();
        map.put("id", job.getId());
        map.put("title", job.getTitle());
        map.put("enterpriseId", job.getEnterpriseId());
        map.put("category", job.getCategory());
        map.put("location", job.getLocation());
        map.put("salary_min", job.getSalaryMin());
        map.put("salary_max", job.getSalaryMax());
        map.put("education", job.getEducation());
        map.put("experience", job.getExperience());
        map.put("description", job.getDescription());
        map.put("requirements", job.getRequirements());
        map.put("jobType", job.getJobType());
        map.put("status", job.getStatus());
        map.put("createdAt", job.getCreatedAt());

        Enterprise enterprise = enterpriseRepository.findById(job.getEnterpriseId()).orElse(null);
        map.put("company", enterprise != null ? enterprise.getCompanyName() : "未知公司");

        return ResponseEntity.ok(map);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createJob(@RequestBody Job job) {
        User currentUser = authService.getCurrentUser();
        if (!User.Role.ENTERPRISE.equals(currentUser.getRole())) {
            throw new RuntimeException("只有企业用户才能发布职位");
        }

        job.setEnterpriseId(currentUser.getId());
        job.setStatus(1);
        Job saved = jobRepository.save(job);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "职位发布成功");
        response.put("job", saved);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateJob(@PathVariable Long id, @RequestBody Job job) {
        User currentUser = authService.getCurrentUser();
        Job existing = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        if (!existing.getEnterpriseId().equals(currentUser.getId())) {
            throw new RuntimeException("无权限修改该职位");
        }

        existing.setTitle(job.getTitle());
        existing.setCategory(job.getCategory());
        existing.setLocation(job.getLocation());
        existing.setSalaryMin(job.getSalaryMin());
        existing.setSalaryMax(job.getSalaryMax());
        existing.setEducation(job.getEducation());
        existing.setExperience(job.getExperience());
        existing.setDescription(job.getDescription());
        existing.setRequirements(job.getRequirements());
        existing.setJobType(job.getJobType());

        Job saved = jobRepository.save(existing);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "职位更新成功");
        response.put("job", saved);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteJob(@PathVariable Long id) {
        User currentUser = authService.getCurrentUser();
        Job existing = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        if (!existing.getEnterpriseId().equals(currentUser.getId())) {
            throw new RuntimeException("无权限删除该职位");
        }

        existing.setStatus(0);
        jobRepository.save(existing);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "职位删除成功");
        return ResponseEntity.ok(response);
    }
}