package com.hr.dto.request;

import javax.validation.constraints.NotNull;

public class ApplyRequest {
    
    @NotNull(message = "职位ID不能为空")
    private Long jobId;
    
    private Long resumeId;
    
    private String coverLetter;
    
    public Long getJobId() {
        return jobId;
    }
    
    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }
    
    public Long getResumeId() {
        return resumeId;
    }
    
    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }
    
    public String getCoverLetter() {
        return coverLetter;
    }
    
    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
}
