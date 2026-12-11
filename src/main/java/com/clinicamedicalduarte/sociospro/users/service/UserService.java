package com.clinicamedicalduarte.sociospro.users.service;

import com.clinicamedicalduarte.sociospro.auth.repository.RefreshTokenRepository;
import com.clinicamedicalduarte.sociospro.auth.service.RefreshTokenService;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.BusinessValidationException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceNotFoundException;
import com.clinicamedicalduarte.sociospro.shared.record.ApiMessageDTO;
import com.clinicamedicalduarte.sociospro.shared.record.PageResponse;
import com.clinicamedicalduarte.sociospro.users.entity.Role;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterResponseDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserSummaryDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserUpdateDTO;
import com.clinicamedicalduarte.sociospro.users.repository.RoleRepository;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import com.clinicamedicalduarte.sociospro.users.utils.UserSpecificationUtil;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode.*;
import static com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode.USER_REGISTERED_SUCCESS;
import static com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode.USER_UPDATED_SUCCESS;
import static com.clinicamedicalduarte.sociospro.shared.utils.StringUtils.normalizeOptional;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    @Transactional(readOnly = true)
    public PageResponse<UserSummaryDTO> getUsers(int page, int size, String search, Boolean isActive){
        String safeSearch = normalizeOptional(search);
        int safePage = Math.max(page,0);
        int safeSize = Math.clamp(size, 1 , 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id").descending());
        Page<User> userList = userRepository.findAll(UserSpecificationUtil.withFilter(safeSearch,isActive), pageable);
        List<UserSummaryDTO> userSummaryDTO = userList.stream()
                .map(user -> new UserSummaryDTO(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRoles().stream()
                                .map(Role::getName)
                                .toList(),
                        user.isActive()

                ))
                .toList();

        return new PageResponse<>(userSummaryDTO,
                userList.getTotalElements(),
                userList.getSize(),
                userList.getTotalPages(),
                userList.getNumber());
    }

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
                USER_REGISTERED_SUCCESS,
                "User registered successfully: " + savedUser.getUsername()

        );

    }

    @Transactional
    public UserRegisterResponseDTO updateUser(UserUpdateDTO dto, Long id){
            String safeUsername = normalizeOptional(dto.username());
            String safeEmail = normalizeOptional(dto.email()).toLowerCase();
            Set<Role> safeRoles = new HashSet<>();

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND,
                        "This userId doesn't exists"));

        if (!user.getUsername().equalsIgnoreCase(safeUsername)){
            if (userRepository.existsByUsernameIgnoreCaseAndIdNot(safeUsername, id)){
                throw new ResourceDuplicatedException(USER_USERNAME_EXISTS,
                        "This username is already taken by other userId");
            }
        }

        if (!user.getEmail().equalsIgnoreCase(safeEmail)){
            if (userRepository.existsByEmailIgnoreCaseAndIdNot(safeEmail, id)){
                throw new ResourceDuplicatedException(USER_EMAIL_EXISTS,
                        "This email is already taken by other userId");
            }
        }

        if (dto.roles() == null || dto.roles().isEmpty()) {
            throw new BusinessValidationException(ROLES_ARE_NULL, "User must have at least one role");
        }

        for (String roleName : dto.roles()){
            String safeName = normalizeOptional(roleName).toUpperCase();
            Role role = roleRepository.findByName(safeName)
                    .orElseThrow(() -> new ResourceNotFoundException(ROLE_NOT_FOUND,
                            "This role name does not exists"));

            safeRoles.add(role);
        }

        user.setUsername(safeUsername);
        user.setEmail(safeEmail);
        user.getRoles().clear();
        user.getRoles().addAll(safeRoles);
        User savedUser = userRepository.save(user);
        List<String> roles = savedUser.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        return new UserRegisterResponseDTO(savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                roles,
                USER_UPDATED_SUCCESS,
                "User was updated successfully");
    }

    @Transactional
    public ApiMessageDTO setActive(Long id, boolean status){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND,
                        "This userId doesn't exists"));

        if (user.isActive() == status){
            return new ApiMessageDTO(SuccessCode.USER_STATUS_UPDATED_SUCCESS.name(),
                    "User has been updated successfully");
        }

        user.setActive(status);
        userRepository.save(user);

        if (!status){
            refreshTokenService.revokeAllRefreshTokensByUserId(id);
        }

        return new ApiMessageDTO(SuccessCode.USER_STATUS_UPDATED_SUCCESS.name(),
                "User has been updated successfully");

    }





}
