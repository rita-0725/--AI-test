package com.hr.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.dto.request.LoginRequest;
import com.hr.dto.request.RegisterRequest;
import com.hr.dto.response.JwtResponse;
import com.hr.entity.User;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 注册功能模块 Controller 层集成测试
 * 测试 AuthController 的 REST API 接口
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private JwtResponse jwtResponse;

    @BeforeEach
    void setUp() {
        // 初始化注册请求
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setPassword("password123");
        registerRequest.setRole("PERSONAL");
        registerRequest.setRealName("张三");
        registerRequest.setPhone("13800138000");
        registerRequest.setEmail("zhangsan@example.com");

        // 初始化登录请求
        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        // 初始化 JWT 响应
        jwtResponse = new JwtResponse("test.jwt.token", 1L, "testuser", "PERSONAL");
    }

    // ==================== 注册接口测试 ====================

    @Test
    @DisplayName("测试注册接口 - 个人用户注册成功")
    void testRegisterPersonalUser() throws Exception {
        // Given
        doNothing().when(authService).register(any(RegisterRequest.class));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string("注册成功"));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("测试注册接口 - 企业用户注册成功")
    void testRegisterEnterpriseUser() throws Exception {
        // Given
        RegisterRequest enterpriseRequest = new RegisterRequest();
        enterpriseRequest.setUsername("testcompany");
        enterpriseRequest.setPassword("password123");
        enterpriseRequest.setRole("ENTERPRISE");
        enterpriseRequest.setCompanyName("测试科技有限公司");
        enterpriseRequest.setContactPerson("李四");
        enterpriseRequest.setContactPhone("13900139000");

        doNothing().when(authService).register(any(RegisterRequest.class));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(enterpriseRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string("注册成功"));
    }

    @Test
    @DisplayName("测试注册接口 - 用户名为空时应返回 500（参数校验异常被全局处理）")
    void testRegisterWithEmptyUsername() throws Exception {
        // Given
        RegisterRequest invalidRequest = new RegisterRequest();
        invalidRequest.setUsername("");
        invalidRequest.setPassword("password123");
        invalidRequest.setRole("PERSONAL");

        // When & Then - 由于 @Valid 校验失败会抛出异常，被全局异常处理器捕获返回 500
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试注册接口 - 密码为空时应返回 500")
    void testRegisterWithEmptyPassword() throws Exception {
        // Given
        RegisterRequest invalidRequest = new RegisterRequest();
        invalidRequest.setUsername("testuser");
        invalidRequest.setPassword("");
        invalidRequest.setRole("PERSONAL");

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试注册接口 - 角色为空时应返回 500")
    void testRegisterWithEmptyRole() throws Exception {
        // Given
        RegisterRequest invalidRequest = new RegisterRequest();
        invalidRequest.setUsername("testuser");
        invalidRequest.setPassword("password123");
        invalidRequest.setRole("");

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试注册接口 - 用户名已存在时应返回 409")
    void testRegisterWithExistingUsername() throws Exception {
        // Given
        doThrow(new RuntimeException("用户名已存在")).when(authService).register(any(RegisterRequest.class));

        // When & Then - "已存在" 被全局异常处理器识别返回 409
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isConflict());
    }

    // ==================== 登录接口测试 ====================

    @Test
    @DisplayName("测试登录接口 - 登录成功")
    void testLoginSuccess() throws Exception {
        // Given
        when(authService.login(any(LoginRequest.class))).thenReturn(jwtResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test.jwt.token"))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.role").value("PERSONAL"));
    }

    @Test
    @DisplayName("测试登录接口 - 用户名为空时应返回 500")
    void testLoginWithEmptyUsername() throws Exception {
        // Given
        LoginRequest invalidRequest = new LoginRequest();
        invalidRequest.setUsername("");
        invalidRequest.setPassword("password123");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试登录接口 - 密码为空时应返回 500")
    void testLoginWithEmptyPassword() throws Exception {
        // Given
        LoginRequest invalidRequest = new LoginRequest();
        invalidRequest.setUsername("testuser");
        invalidRequest.setPassword("");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试登录接口 - 用户不存在时应返回 404")
    void testLoginWithNonExistentUser() throws Exception {
        // Given
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("用户不存在: testuser"));

        // When & Then - "不存在" 被全局异常处理器识别返回 404
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isNotFound());
    }

    // ==================== 其他接口测试 ====================

    @Test
    @DisplayName("测试测试接口")
    void testTestEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/test"))
                .andExpect(status().isOk())
                .andExpect(content().string("Test endpoint is working!"));
    }
}