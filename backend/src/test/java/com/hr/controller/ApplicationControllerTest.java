package com.hr.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.dto.request.ApplyRequest;
import com.hr.entity.JobApplication;
import com.hr.entity.PersonalUser;
import com.hr.entity.User;
import com.hr.service.ApplicationService;
import com.hr.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 职位申请功能模块 Controller 层集成测试
 * 测试 ApplicationController 的 REST API 接口
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationService applicationService;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private ApplyRequest applyRequest;
    private JobApplication jobApplication;
    private PersonalUser personalUser;

    @BeforeEach
    void setUp() {
        // 初始化申请请求
        applyRequest = new ApplyRequest();
        applyRequest.setJobId(100L);
        applyRequest.setResumeId(50L);
        applyRequest.setCoverLetter("我对这个职位非常感兴趣");

        // 初始化申请记录
        jobApplication = new JobApplication();
        jobApplication.setId(1L);
        jobApplication.setJobId(100L);
        jobApplication.setResumeId(50L);
        jobApplication.setUserId(1L);
        jobApplication.setEnterpriseId(10L);
        jobApplication.setStatus("PENDING");
        jobApplication.setCoverLetter("我对这个职位非常感兴趣");

        // 初始化个人用户
        personalUser = new PersonalUser();
        personalUser.setId(1L);
        personalUser.setUsername("testuser");
        personalUser.setRole(User.Role.PERSONAL);
        personalUser.setRealName("张三");
    }

    // ==================== 申请职位接口测试 ====================

    @Test
    @DisplayName("测试申请职位接口 - 个人用户申请成功")
    @WithMockUser(username = "testuser", roles = "PERSONAL")
    void testApplySuccess() throws Exception {
        // Given
        when(authService.getCurrentUser()).thenReturn(personalUser);
        when(applicationService.apply(any(ApplyRequest.class), anyLong(), anyLong(), anyLong()))
                .thenReturn(jobApplication);

        // When & Then
        mockMvc.perform(post("/api/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("申请成功"))
                .andExpect(jsonPath("$.application.id").value(1))
                .andExpect(jsonPath("$.application.status").value("PENDING"));
    }

    @Test
    @DisplayName("测试申请职位接口 - 职位ID为空时应返回 500")
    @WithMockUser(username = "testuser", roles = "PERSONAL")
    void testApplyWithEmptyJobId() throws Exception {
        // Given
        ApplyRequest invalidRequest = new ApplyRequest();
        invalidRequest.setJobId(null);

        when(authService.getCurrentUser()).thenReturn(personalUser);

        // When & Then
        mockMvc.perform(post("/api/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试申请职位接口 - 企业用户申请应返回 500")
    @WithMockUser(username = "testcompany", roles = "ENTERPRISE")
    void testApplyWithEnterpriseUser() throws Exception {
        // Given
        User enterpriseUser = new User();
        enterpriseUser.setId(2L);
        enterpriseUser.setUsername("testcompany");
        enterpriseUser.setRole(User.Role.ENTERPRISE);

        when(authService.getCurrentUser()).thenReturn(enterpriseUser);

        // When & Then - "只有个人用户才能申请职位" 不包含"无权限"关键字，返回 500
        mockMvc.perform(post("/api/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试申请职位接口 - 未登录时应返回 403")
    void testApplyWithoutLogin() throws Exception {
        // When & Then - 未登录访问需要认证的接口返回 403
        mockMvc.perform(post("/api/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isForbidden());
    }

    // ==================== 查询申请记录接口测试 ====================

    @Test
    @DisplayName("测试查询申请记录接口 - 个人用户查询成功")
    @WithMockUser(username = "testuser", roles = "PERSONAL")
    void testGetApplicationsByUser() throws Exception {
        // Given
        JobApplication app1 = new JobApplication();
        app1.setId(1L);
        app1.setUserId(1L);
        app1.setJobId(100L);
        app1.setStatus("PENDING");

        JobApplication app2 = new JobApplication();
        app2.setId(2L);
        app2.setUserId(1L);
        app2.setJobId(101L);
        app2.setStatus("ACCEPTED");

        List<JobApplication> applications = Arrays.asList(app1, app2);

        when(authService.getCurrentUser()).thenReturn(personalUser);
        when(applicationService.getApplicationsByUser(1L)).thenReturn(applications);

        // When & Then
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[1].status").value("ACCEPTED"));
    }

    @Test
    @DisplayName("测试查询申请记录接口 - 企业用户查询成功")
    @WithMockUser(username = "testcompany", roles = "ENTERPRISE")
    void testGetApplicationsByEnterprise() throws Exception {
        // Given
        User enterpriseUser = new User();
        enterpriseUser.setId(10L);
        enterpriseUser.setUsername("testcompany");
        enterpriseUser.setRole(User.Role.ENTERPRISE);

        JobApplication app1 = new JobApplication();
        app1.setId(1L);
        app1.setEnterpriseId(10L);
        app1.setJobId(100L);
        app1.setStatus("PENDING");

        List<JobApplication> applications = Arrays.asList(app1);

        when(authService.getCurrentUser()).thenReturn(enterpriseUser);
        when(applicationService.getApplicationsByEnterprise(10L)).thenReturn(applications);

        // When & Then
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].enterpriseId").value(10));
    }

    @Test
    @DisplayName("测试查询申请记录接口 - 未登录时应返回 403")
    void testGetApplicationsWithoutLogin() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isForbidden());
    }

    // ==================== 更新申请状态接口测试 ====================

    @Test
    @DisplayName("测试更新申请状态接口 - 企业用户更新成功")
    @WithMockUser(username = "testcompany", roles = "ENTERPRISE")
    void testUpdateStatusSuccess() throws Exception {
        // Given
        User enterpriseUser = new User();
        enterpriseUser.setId(10L);
        enterpriseUser.setUsername("testcompany");
        enterpriseUser.setRole(User.Role.ENTERPRISE);

        JobApplication updatedApplication = new JobApplication();
        updatedApplication.setId(1L);
        updatedApplication.setStatus("ACCEPTED");

        when(authService.getCurrentUser()).thenReturn(enterpriseUser);
        when(applicationService.updateStatus(1L, "ACCEPTED")).thenReturn(updatedApplication);

        // When & Then
        mockMvc.perform(put("/api/applications/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"ACCEPTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    @DisplayName("测试更新申请状态接口 - 个人用户无权限应返回 403")
    @WithMockUser(username = "testuser", roles = "PERSONAL")
    void testUpdateStatusWithPersonalUser() throws Exception {
        // Given
        when(authService.getCurrentUser()).thenReturn(personalUser);

        // When & Then - "无权限" 被全局异常处理器识别返回 403
        mockMvc.perform(put("/api/applications/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"ACCEPTED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("测试更新申请状态接口 - 未登录时应返回 500")
    void testUpdateStatusWithoutLogin() throws Exception {
        // When & Then - 未登录时 getCurrentUser 抛出异常，返回 500
        mockMvc.perform(put("/api/applications/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"ACCEPTED\"}"))
                .andExpect(status().isInternalServerError());
    }
}