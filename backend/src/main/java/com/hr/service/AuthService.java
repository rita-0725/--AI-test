package com.hr.service;

import com.hr.dto.request.LoginRequest;
import com.hr.dto.request.RegisterRequest;
import com.hr.dto.response.JwtResponse;
import com.hr.entity.Admin;
import com.hr.entity.Enterprise;
import com.hr.entity.PersonalUser;
import com.hr.entity.User;
import com.hr.repository.PersonalUserRepository;
import com.hr.repository.EnterpriseRepository;
import com.hr.repository.AdminRepository;
import com.hr.repository.UserRepository;
import com.hr.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PersonalUserRepository personalUserRepository;
    
    @Autowired
    private EnterpriseRepository enterpriseRepository;
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    public JwtResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在: " + request.getUsername()));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        String jwt = jwtUtils.generateToken(user);
        return new JwtResponse(jwt, user.getId(), user.getUsername(), user.getRole().name());
    }
    
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
    
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        
        switch (request.getRole().toUpperCase()) {
            case "PERSONAL":
                PersonalUser personalUser = new PersonalUser();
                personalUser.setUsername(request.getUsername());
                personalUser.setPassword(encodedPassword);
                personalUser.setRole(User.Role.PERSONAL);
                personalUser.setRealName(request.getRealName());
                personalUser.setPhone(request.getPhone());
                personalUser.setEmail(request.getEmail());
                personalUserRepository.save(personalUser);
                break;
            case "ENTERPRISE":
                Enterprise enterprise = new Enterprise();
                enterprise.setUsername(request.getUsername());
                enterprise.setPassword(encodedPassword);
                enterprise.setRole(User.Role.ENTERPRISE);
                enterprise.setCompanyName(request.getCompanyName());
                enterprise.setContactPerson(request.getContactPerson());
                enterprise.setContactPhone(request.getContactPhone());
                enterpriseRepository.save(enterprise);
                break;
            default:
                throw new RuntimeException("无效的角色类型");
        }
    }
    
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未登录");
        }
        
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return (User) principal;
        } else if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
        } else {
            throw new RuntimeException("无法获取当前用户信息");
        }
    }
}
