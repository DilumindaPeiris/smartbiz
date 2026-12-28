package com.smartbiz.service;

import com.smartbiz.dto.auth.AuthResponse;
import com.smartbiz.dto.auth.LoginRequest;
import com.smartbiz.dto.auth.RegisterRequest;
import com.smartbiz.entity.Business;
import com.smartbiz.entity.Role;
import com.smartbiz.entity.SubscriptionPlan;
import com.smartbiz.entity.User;
import com.smartbiz.repository.BusinessRepository;
import com.smartbiz.repository.SubscriptionPlanRepository;
import com.smartbiz.repository.UserRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for registering SME owners and authenticating users with JWT.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final SubscriptionPlanRepository planRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            BusinessRepository businessRepository,
            SubscriptionPlanRepository planRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.businessRepository = businessRepository;
        this.planRepository = planRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        // 1. Create the new Business on the default FREE plan
        SubscriptionPlan freePlan = planRepository.findByName("FREE").orElse(null);

        Business business = new Business();
        business.setName(request.getBusinessName().trim());
        business.setIndustry(request.getIndustry());
        business.setEmail(normalizedEmail);
        business.setPhone(request.getPhone());
        business.setAddress(request.getAddress());
        business.setStatus("ACTIVE");
        business.setSubscriptionPlan(freePlan);
        business = businessRepository.save(business);

        // 2. Create the Business Owner user with a BCrypt-hashed password
        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.OWNER);
        user.setBusiness(business);
        user.setActive(true);
        user = userRepository.save(user);

        // 3. Generate JWT token so the user is logged in immediately
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        return buildAuthResponse(token, userDetails);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // Prevent login if the user's business has been suspended by an Admin
        if (userDetails.getBusinessId() != null) {
            Business business = businessRepository.findById(userDetails.getBusinessId()).orElse(null);
            if (business != null && !"ACTIVE".equalsIgnoreCase(business.getStatus())) {
                throw new IllegalStateException("Your business account is currently suspended. Contact support.");
            }
        }

        String token = jwtService.generateToken(userDetails);
        return buildAuthResponse(token, userDetails);
    }

    private AuthResponse buildAuthResponse(String token, CustomUserDetails userDetails) {
        return new AuthResponse(
                token,
                userDetails.getUserId(),
                userDetails.getFullName(),
                userDetails.getUsername(),
                userDetails.getRole().name(),
                userDetails.getBusinessId(),
                userDetails.getBusinessName()
        );
    }
}
