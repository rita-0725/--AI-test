package com.hr.repository;

import com.hr.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByEnterpriseId(Long enterpriseId);
    List<Job> findByStatus(Integer status);
}
