package com.hr.service;

import com.hr.dto.request.LoginRequest;
import com.hr.dto.request.RegisterRequest;
import com.hr.dto.response.JwtResponse;
import com.hr.entity.PersonalUser;
import com.hr.entity.User;
import com.hr.repository.AdminRepository;
import com.hr.repository.EnterpriseRepository;
import com.hr.repository.PersonalUserRepository;
import com.hr.repository.UserRepository;
import com.hr.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 注册功能模块单元测试
 * 测试 AuthService 中的注册和登录相关方法
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PersonalUserRepository personalUserRepository;

    @Mock
    private EnterpriseRepository enterpriseRepository;

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest personalRegisterRequest;
    private RegisterRequest enterpriseRegisterRequest;
    private PersonalUser personalUser;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        // 初始化个人用户注册请求
        personalRegisterRequest = new RegisterRequest();
        personalRegisterRequest.setUsername("testuser");
        personalRegisterRequest.setPassword("password123");
        personalRegisterRequest.setRole("PERSONAL");
        personalRegisterRequest.setRealName("张三");
        personalRegisterRequest.setPhone("13800138000");
        personalRegisterRequest.setEmail("zhangsan@example.com");

        // 初始化企业用户注册请求
        enterpriseRegisterRequest = new RegisterRequest();
        enterpriseRegisterRequest.setUsername("testcompany");
        enterpriseRegisterRequest.setPassword("password123");
        enterpriseRegisterRequest.setRole("ENTERPRISE");
        enterpriseRegisterRequest.setCompanyName("测试科技有限公司");
        enterpriseRegisterRequest.setContactPerson("李四");
        enterpriseRegisterRequest.setContactPhone("13900139000");

        // 初始化个人用户实体
        personalUser = new PersonalUser();
        personalUser.setId(1L);
        personalUser.setUsername("testuser");
        personalUser.setPassword("encodedPassword");
        personalUser.setRole(User.Role.PERSONAL);
        personalUser.setRealName("张三");
        personalUser.setPhone("13800138000");
        personalUser.setEmail("zhangsan@example.com");

        // 初始化登录请求
        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    // ==================== 注册功能测试 ====================

    @Test
    @DisplayName("测试个人用户注册成功")
    void testRegisterPersonalUserSuccess() {
        // Given
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(personalUserRepository.save(any(PersonalUser.class))).thenReturn(personalUser);

        // When
        assertDoesNotThrow(() -> authService.register(personalRegisterRequest));

        // Then
        verify(userRepository).existsByUsername("testuser");
        verify(passwordEncoder).encode("password123");
        verify(personalUserRepository).save(any(PersonalUser.class));
    }

    @Test
    @DisplayName("测试企业用户注册成功")
    void testRegisterEnterpriseUserSuccess() {
        // Given
        when(userRepository.existsByUsername("testcompany")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        assertDoesNotThrow(() -> authService.register(enterpriseRegisterRequest));

        // Then
        verify(userRepository).existsByUsername("testcompany");
        verify(passwordEncoder).encode("password123");
        verify(enterpriseRepository).save(any());
    }

    @Test
    @DisplayName("测试注册时用户名已存在，应抛出异常")
    void testRegisterUsernameAlreadyExists() {
        // Given
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(personalRegisterRequest);
        });
        assertEquals("用户名已存在", exception.getMessage());
        verify(userRepository).existsByUsername("testuser");
        verify(personalUserRepository, never()).save(any());
    }

    @Test
    @DisplayName("测试注册时密码被正确加密")
    void testRegisterPasswordEncoded() {
        // Given
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        authService.register(personalRegisterRequest);

        // Then
        verify(passwordEncoder).encode("password123");
    }

    @Test
    @DisplayName("测试注册时无效角色类型，应抛出异常")
    void testRegisterInvalidRole() {
        // Given
        RegisterRequest invalidRequest = new RegisterRequest();
        invalidRequest.setUsername("testuser");
        invalidRequest.setPassword("password123");
        invalidRequest.setRole("INVALID_ROLE");

        when(userRepository.existsByUsername("testuser")).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(invalidRequest);
        });
        assertEquals("无效的角色类型", exception.getMessage());
    }

    @Test
    @DisplayName("测试注册时角色大小写不敏感")
    void testRegisterRoleCaseInsensitive() {
        // Given
        RegisterRequest lowerCaseRequest = new RegisterRequest();
        lowerCaseRequest.setUsername("testuser2");
        lowerCaseRequest.setPassword("password123");
        lowerCaseRequest.setRole("personal");
        lowerCaseRequest.setRealName("王五");

        when(userRepository.existsByUsername("testuser2")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        assertDoesNotThrow(() -> authService.register(lowerCaseRequest));

        // Then
        verify(personalUserRepository).save(any(PersonalUser.class));
    }

    // ==================== 登录功能测试 ====================

    @Test
    @DisplayName("测试登录成功")
    void testLoginSuccess() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(personalUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtUtils.generateToken(any(User.class))).thenReturn("test.jwt.token");

        // When
        JwtResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("test.jwt.token", response.getToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("PERSONAL", response.getRole());
        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("password123", "encodedPassword");
    }

    @Test
    @DisplayName("测试登录时用户不存在，应抛出异常")
    void testLoginUserNotFound() {
        // Given
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        loginRequest.setUsername("nonexistent");

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });
        assertTrue(exception.getMessage().contains("用户不存在"));
    }

    @Test
    @DisplayName("测试登录时密码错误，应抛出异常")
    void testLoginWrongPassword() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(personalUser));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);
        loginRequest.setPassword("wrongpassword");

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });
        assertEquals("密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("测试密码加密方法")
    void testEncodePassword() {
        // Given
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");

        // When
        String result = authService.encodePassword("rawPassword");

        // Then
        assertEquals("encodedPassword", result);
        verify(passwordEncoder).encode("rawPassword");
    }
}