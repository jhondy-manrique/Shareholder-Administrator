package com.clinicamedicalduarte.sociospro.users.service;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.BusinessValidationException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import com.clinicamedicalduarte.sociospro.users.entity.Role;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterResponseDTO;
import com.clinicamedicalduarte.sociospro.users.repository.RoleRepository;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;




    @Transactional
    public UserRegisterResponseDTO registerUser(UserRegisterDTO dto) {
        String normalizedEmail = dto.email().trim().toLowerCase();
        String normalizedUsername = dto.username().trim();

        if (!dto.isPasswordMatching()) {
            throw new BusinessValidationException(ErrorCode.USER_PASSWORDS_MISMATCH, "Passwords do not match.");
        }
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new ResourceDuplicatedException(ErrorCode.USER_USERNAME_EXISTS, "This username already exists.");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResourceDuplicatedException(ErrorCode.USER_EMAIL_EXISTS, "This email already exists.");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(dto.password()));
        roleRepository.findByName("USER").ifPresent(role -> user.getRoles().add(role));
        User savedUser = userRepository.save(user);
        List<String> roles = savedUser.getRoles().stream().map(Role::getName).toList();
        return new UserRegisterResponseDTO(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
                roles,
                SuccessCode.USER_REGISTERED_SUCCESS.name(),
                "User registered successfully: " + savedUser.getUsername()

        );

    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
