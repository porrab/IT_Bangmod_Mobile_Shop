package com.example.backend.services;

import com.example.backend.dtos.*;
import com.example.backend.entities.*;
import com.example.backend.exceptions.EmailConflictException;
import com.example.backend.exceptions.LoginException;
import com.example.backend.exceptions.UserActiveException;
import com.example.backend.models.AuthUser;
import com.example.backend.repositories.UserRepository;
import com.example.backend.security.JWTUtils;
import com.example.backend.validators.RegisterValidator;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import com.example.backend.exceptions.JWTInvalidException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EmailService emailService;
    @Autowired private FileStorageService fileStorageService;
    @Autowired private RegisterValidator registerValidator;
    @Autowired private ModelMapper modelMapper;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserDetailsService userDetailsService;
    @Autowired private JWTUtils jwtUtils;

    // ===================== User Registration =====================
    @Transactional
    public Object registerUser(UserRegistrationDto dto, MultipartFile idCardFront, MultipartFile idCardBack) {
        registerValidator.checkPassword(dto);

        if (userRepository.existsByEmailAndIsActiveTrue(dto.getEmail())) {
            throw new IllegalArgumentException("Email address already in use");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email address is waiting for verification");
        }

        Role role = Role.valueOf(dto.getUserTypeString().toUpperCase());
        User userToSave = (role == Role.SELLER) ? createSellerFromDto(dto, idCardFront, idCardBack) : new Buyer();

        userToSave.setNickName(dto.getNickName());
        userToSave.setEmail(dto.getEmail());
        userToSave.setFullName(dto.getFullName());
        userToSave.setUserType(role);
        userToSave.setPassword(passwordEncoder.encode(dto.getPassword()));
        userToSave.setTokenExpiryDate(Instant.now().plus(1, ChronoUnit.DAYS));
        userToSave.setVerificationToken(UUID.randomUUID().toString());

        User savedUser = userRepository.save(userToSave);
        emailService.sendVerificationEmail(savedUser);

        return mapToResponseDto(savedUser);
    }

    private Seller createSellerFromDto(UserRegistrationDto dto, MultipartFile front, MultipartFile back) {
        Seller seller = new Seller();
        seller.setPhoneNumber(dto.getPhoneNumber());
        seller.setBankAccount(dto.getBankAccount());
        seller.setBankName(dto.getBankName());
        seller.setIdCardNumber(dto.getIdCardNumber());

        if (front != null && !front.isEmpty()) {
            seller.setIdCardImageFront(fileStorageService.storeFile(front));
        }
        if (back != null && !back.isEmpty()) {
            seller.setIdCardImageBack(fileStorageService.storeFile(back));
        }

        return seller;
    }

    // ===================== Email Verification =====================
    @Transactional
    public Object verifyUser(String token) {
        User user = userRepository.findByVerificationToken(token);
        if (user == null) throw new IllegalArgumentException("Invalid verification token");
        if (Boolean.TRUE.equals(user.getIsActive())) throw new EmailConflictException("Email already verified");
        if (user.getTokenExpiryDate().isBefore(Instant.now())) {
            user.setVerificationToken(null);
            user.setTokenExpiryDate(null);
            user.setIsActive(false);
            userRepository.save(user);
            throw new IllegalArgumentException("Expired verification token");
        }

        user.setIsActive(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        return mapToResponseDto(user);
    }

    // ===================== CRUD Operations =====================
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public void updateProfile(Integer id, UserUpdateDto dto) {
        User user = getUserById(id);
        user.setFullName(dto.getFullName());
        user.setNickName(dto.getNickName());
        userRepository.save(user);
    }

    @Transactional
    public User deleteUser(String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) userRepository.delete(user);
        return user;
    }

    // ===================== Authentication =====================
    public AuthResponse loginUser(AuthRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) throw new LoginException("Email or Password is incorrect");
        if (!user.getIsActive()) throw new UserActiveException("You need to activate your account before signing in.");

        TokenResponse tokens = createTokenResponse(request.getEmail(), request.getPassword());
        addRefreshTokenCookie(response, tokens.getRefreshToken());

        return new AuthResponse(tokens.getAccessToken(), mapToResponseDto(user));
    }

    public TokenResponse createTokenResponse(String email, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        } catch (Exception e) {
            throw new BadCredentialsException("Email or Password is incorrect");
        }

        UserDetails user = userDetailsService.loadUserByUsername(email);
        String accessToken = jwtUtils.generateAccessToken((AuthUser) user);
        String refreshToken = jwtUtils.generateRefreshToken((AuthUser) user);

        return new TokenResponse(accessToken, refreshToken);
    }

    private void addRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refresh_token", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);
    }

    public String refreshAccessToken(String refreshToken) {
        jwtUtils.validateTokenOrThrow(refreshToken, "REFRESH_TOKEN");

        String email = (String) jwtUtils.getJWTClaims(refreshToken).get("sub");
        if (email == null || email.isBlank()) throw new JWTInvalidException("Invalid Token: no subject");

        User user = userRepository.findByEmail(email);
        if (user == null) throw new org.springframework.data.rest.webmvc.ResourceNotFoundException("User not found");
        if (!Boolean.TRUE.equals(user.getIsActive())) throw new UserActiveException("User is not active");

        return jwtUtils.generateAccessToken(new AuthUser(user));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // ===================== DTO Mapper =====================
    public Object mapToResponseDto(User user) {
        if (user instanceof Seller) return modelMapper.map(user, SellerResponseDto.class);
        else return modelMapper.map(user, BuyerResponseDto.class);
    }
}