package com.hr.entity;

import lombok.*;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "resumes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resume {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(length = 100)
    private String title;
    
    @Column(name = "real_name", length = 50)
    private String realName;
    
    @Column(length = 20)
    private String phone;
    
    @Column(length = 100)
    private String email;
    
    @Column(length = 10)
    private String gender;
    
    @Column(length = 50)
    private String education;
    
    @Column(length = 100)
    private String school;
    
    @Column(length = 50)
    private String major;
    
    @Column(length = 100)
    private String address;
    
    @Column(name = "work_experience", columnDefinition = "TEXT")
    private String workExperience;
    
    @Column(name = "project_experience", columnDefinition = "TEXT")
    private String projectExperience;
    
    @Column(columnDefinition = "TEXT")
    private String skills;
    
    @Column(name = "self_introduction", columnDefinition = "TEXT")
    private String selfIntroduction;
    
    @Column(name = "is_default")
    private Integer isDefault = 0;
    
    @Column(name = "created_at")
    private Date createdAt;
    
    @Column(name = "updated_at")
    private Date updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        updatedAt = new Date();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Date();
    }
}
