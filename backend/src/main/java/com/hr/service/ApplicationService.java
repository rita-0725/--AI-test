package com.hr.service;

import com.hr.dto.request.ApplyRequest;
import com.hr.entity.JobApplication;
import com.hr.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {
    
    @Autowired
    private ApplicationRepository applicationRepository;
    
    public JobApplication apply(ApplyRequest request, Long userId, Long resumeId, Long enterpriseId) {
        JobApplication application = new JobApplication();
        application.setJobId(request.getJobId());
        application.setResumeId(resumeId);
        application.setUserId(userId);
        application.setEnterpriseId(enterpriseId);
        application.setStatus("PENDING");
        application.setCoverLetter(request.getCoverLetter());
        
        return applicationRepository.save(application);
    }
    
    public List<JobApplication> getApplicationsByUser(Long userId) {
        return applicationRepository.findByUserId(userId);
    }
    
    public List<JobApplication> getApplicationsByEnterprise(Long enterpriseId) {
        return applicationRepository.findByEnterpriseId(enterpriseId);
    }
    
    public JobApplication updateStatus(Long id, String status) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));
        application.setStatus(status);
        return applicationRepository.save(application);
    }
}
