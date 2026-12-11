package com.clinicamedicalduarte.sociospro.users.service;

import com.clinicamedicalduarte.sociospro.shared.exceptions.BusinessValidationException;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import com.clinicamedicalduarte.sociospro.users.entity.Role;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterResponseDTO;
import com.clinicamedicalduarte.sociospro.users.repository.RoleRepository;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserReturnsSuccessCodeWhenValid() {
        UserRegisterDTO dto = new UserRegisterDTO("jperez", "jperez@cmd.com", "Secret123!", "Secret123!");
        Role userRole = new Role("USER", "Standard system userId");

        when(userRepository.existsByUsernameIgnoreCase("jperez")).thenReturn(false);
        when(userRepository.existsByEmail("jperez@cmd.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123!")).thenReturn("encoded");
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        UserRegisterResponseDTO response = userService.registerUser(dto);

        assertEquals("USER_REGISTERED_SUCCESS", response.code());
        assertEquals("jperez", response.username());
    }

    @Test
    void registerUserThrowsSpecificErrorCodesOnValidationAndDuplicates() {
        UserRegisterDTO mismatchDto = new UserRegisterDTO("jperez", "jperez@cmd.com", "Secret123!", "Other123!");
        BusinessValidationException mismatch = assertThrows(
                BusinessValidationException.class,
                () -> userService.registerUser(mismatchDto)
        );
        assertEquals(ErrorCode.USER_PASSWORDS_MISMATCH, mismatch.getErrorCode());

        UserRegisterDTO dupUserDto = new UserRegisterDTO("jperez", "jperez@cmd.com", "Secret123!", "Secret123!");
        when(userRepository.existsByUsernameIgnoreCase("jperez")).thenReturn(true);
        ResourceDuplicatedException dupUser = assertThrows(
                ResourceDuplicatedException.class,
                () -> userService.registerUser(dupUserDto)
        );
        assertEquals(ErrorCode.USER_USERNAME_EXISTS, dupUser.getErrorCode());

        when(userRepository.existsByUsernameIgnoreCase("jperez")).thenReturn(false);
        when(userRepository.existsByEmail("jperez@cmd.com")).thenReturn(true);
        ResourceDuplicatedException dupEmail = assertThrows(
                ResourceDuplicatedException.class,
                () -> userService.registerUser(dupUserDto)
        );
        assertEquals(ErrorCode.USER_EMAIL_EXISTS, dupEmail.getErrorCode());
    }
}
