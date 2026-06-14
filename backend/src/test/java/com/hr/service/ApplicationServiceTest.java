package com.hr.service;

import com.hr.dto.request.ApplyRequest;
import com.hr.entity.JobApplication;
import com.hr.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 职位申请功能模块单元测试
 * 测试 ApplicationService 中的申请相关方法
 */
@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private ApplyRequest applyRequest;
    private JobApplication jobApplication;
    private JobApplication savedApplication;

    @BeforeEach
    void setUp() {
        // 初始化职位申请请求
        applyRequest = new ApplyRequest();
        applyRequest.setJobId(100L);
        applyRequest.setResumeId(50L);
        applyRequest.setCoverLetter("我对这个职位非常感兴趣，希望能有机会加入贵公司。");

        // 初始化申请记录
        jobApplication = new JobApplication();
        jobApplication.setJobId(100L);
        jobApplication.setResumeId(50L);
        jobApplication.setUserId(1L);
        jobApplication.setEnterpriseId(10L);
        jobApplication.setStatus("PENDING");
        jobApplication.setCoverLetter("我对这个职位非常感兴趣，希望能有机会加入贵公司。");

        // 初始化保存后的申请记录
        savedApplication = new JobApplication();
        savedApplication.setId(1L);
        savedApplication.setJobId(100L);
        savedApplication.setResumeId(50L);
        savedApplication.setUserId(1L);
        savedApplication.setEnterpriseId(10L);
        savedApplication.setStatus("PENDING");
        savedApplication.setCoverLetter("我对这个职位非常感兴趣，希望能有机会加入贵公司。");
    }

    // ==================== 申请职位功能测试 ====================

    @Test
    @DisplayName("测试申请职位成功")
    void testApplySuccess() {
        // Given
        Long userId = 1L;
        Long resumeId = 50L;
        Long enterpriseId = 10L;
        when(applicationRepository.save(any(JobApplication.class))).thenReturn(savedApplication);

        // When
        JobApplication result = applicationService.apply(applyRequest, userId, resumeId, enterpriseId);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(100L, result.getJobId());
        assertEquals(50L, result.getResumeId());
        assertEquals(1L, result.getUserId());
        assertEquals(10L, result.getEnterpriseId());
        assertEquals("PENDING", result.getStatus());
        verify(applicationRepository).save(any(JobApplication.class));
    }

    @Test
    @DisplayName("测试申请职位时状态默认为 PENDING")
    void testApplyDefaultStatus() {
        // Given
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(invocation -> {
            JobApplication app = invocation.getArgument(0);
            app.setId(1L);
            return app;
        });

        // When
        JobApplication result = applicationService.apply(applyRequest, 1L, 50L, 10L);

        // Then
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    @DisplayName("测试申请职位时无求职信也能成功")
    void testApplyWithoutCoverLetter() {
        // Given
        ApplyRequest requestWithoutCoverLetter = new ApplyRequest();
        requestWithoutCoverLetter.setJobId(100L);
        requestWithoutCoverLetter.setResumeId(50L);

        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(invocation -> {
            JobApplication app = invocation.getArgument(0);
            app.setId(1L);
            return app;
        });

        // When
        JobApplication result = applicationService.apply(requestWithoutCoverLetter, 1L, 50L, 10L);

        // Then
        assertNotNull(result);
        assertNull(result.getCoverLetter());
    }

    @Test
    @DisplayName("测试申请职位时正确设置所有字段")
    void testApplySetsAllFields() {
        // Given
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(invocation -> {
            JobApplication app = invocation.getArgument(0);
            app.setId(1L);
            return app;
        });

        // When
        JobApplication result = applicationService.apply(applyRequest, 1L, 50L, 10L);

        // Then
        assertEquals(100L, result.getJobId());
        assertEquals(50L, result.getResumeId());
        assertEquals(1L, result.getUserId());
        assertEquals(10L, result.getEnterpriseId());
        assertEquals("PENDING", result.getStatus());
        assertEquals("我对这个职位非常感兴趣，希望能有机会加入贵公司。", result.getCoverLetter());
    }

    // ==================== 查询申请记录测试 ====================

    @Test
    @DisplayName("测试根据用户ID查询申请记录")
    void testGetApplicationsByUser() {
        // Given
        Long userId = 1L;
        JobApplication app1 = new JobApplication();
        app1.setId(1L);
        app1.setUserId(userId);
        app1.setJobId(100L);
        app1.setStatus("PENDING");

        JobApplication app2 = new JobApplication();
        app2.setId(2L);
        app2.setUserId(userId);
        app2.setJobId(101L);
        app2.setStatus("ACCEPTED");

        List<JobApplication> applications = Arrays.asList(app1, app2);
        when(applicationRepository.findByUserId(userId)).thenReturn(applications);

        // When
        List<JobApplication> result = applicationService.getApplicationsByUser(userId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("PENDING", result.get(0).getStatus());
        assertEquals("ACCEPTED", result.get(1).getStatus());
        verify(applicationRepository).findByUserId(userId);
    }

    @Test
    @DisplayName("测试用户无申请记录时返回空列表")
    void testGetApplicationsByUserEmpty() {
        // Given
        Long userId = 999L;
        when(applicationRepository.findByUserId(userId)).thenReturn(Arrays.asList());

        // When
        List<JobApplication> result = applicationService.getApplicationsByUser(userId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("测试根据企业ID查询申请记录")
    void testGetApplicationsByEnterprise() {
        // Given
        Long enterpriseId = 10L;
        JobApplication app1 = new JobApplication();
        app1.setId(1L);
        app1.setEnterpriseId(enterpriseId);
        app1.setJobId(100L);
        app1.setStatus("PENDING");

        List<JobApplication> applications = Arrays.asList(app1);
        when(applicationRepository.findByEnterpriseId(enterpriseId)).thenReturn(applications);

        // When
        List<JobApplication> result = applicationService.getApplicationsByEnterprise(enterpriseId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getEnterpriseId());
        verify(applicationRepository).findByEnterpriseId(enterpriseId);
    }

    // ==================== 更新申请状态测试 ====================

    @Test
    @DisplayName("测试更新申请状态成功")
    void testUpdateStatusSuccess() {
        // Given
        Long applicationId = 1L;
        JobApplication existingApplication = new JobApplication();
        existingApplication.setId(applicationId);
        existingApplication.setStatus("PENDING");

        JobApplication updatedApplication = new JobApplication();
        updatedApplication.setId(applicationId);
        updatedApplication.setStatus("ACCEPTED");

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(existingApplication));
        when(applicationRepository.save(any(JobApplication.class))).thenReturn(updatedApplication);

        // When
        JobApplication result = applicationService.updateStatus(applicationId, "ACCEPTED");

        // Then
        assertNotNull(result);
        assertEquals("ACCEPTED", result.getStatus());
        verify(applicationRepository).findById(applicationId);
        verify(applicationRepository).save(any(JobApplication.class));
    }

    @Test
    @DisplayName("测试更新申请状态为 REJECTED")
    void testUpdateStatusToRejected() {
        // Given
        Long applicationId = 1L;
        JobApplication existingApplication = new JobApplication();
        existingApplication.setId(applicationId);
        existingApplication.setStatus("PENDING");

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(existingApplication));
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        JobApplication result = applicationService.updateStatus(applicationId, "REJECTED");

        // Then
        assertEquals("REJECTED", result.getStatus());
    }

    @Test
    @DisplayName("测试更新不存在的申请记录，应抛出异常")
    void testUpdateStatusNotFound() {
        // Given
        Long applicationId = 999L;
        when(applicationRepository.findById(applicationId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            applicationService.updateStatus(applicationId, "ACCEPTED");
        });
        assertEquals("申请记录不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试多次更新申请状态")
    void testUpdateStatusMultipleTimes() {
        // Given
        Long applicationId = 1L;
        JobApplication application = new JobApplication();
        application.setId(applicationId);
        application.setStatus("PENDING");

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When - 第一次更新
        JobApplication result1 = applicationService.updateStatus(applicationId, "ACCEPTED");
        assertEquals("ACCEPTED", result1.getStatus());

        // When - 第二次更新
        application.setStatus("ACCEPTED");
        JobApplication result2 = applicationService.updateStatus(applicationId, "REJECTED");
        assertEquals("REJECTED", result2.getStatus());

        // Then
        verify(applicationRepository, times(2)).findById(applicationId);
        verify(applicationRepository, times(2)).save(any(JobApplication.class));
    }
}