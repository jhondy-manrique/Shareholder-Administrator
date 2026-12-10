package com.clinicamedicalduarte.sociospro.users.controller;

import com.clinicamedicalduarte.sociospro.shared.record.ApiMessageDTO;
import com.clinicamedicalduarte.sociospro.shared.record.PageResponse;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserRegisterResponseDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserSummaryDTO;
import com.clinicamedicalduarte.sociospro.users.record.UserUpdateDTO;
import com.clinicamedicalduarte.sociospro.users.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<PageResponse<UserSummaryDTO>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean status
    ){
        PageResponse<UserSummaryDTO> pageResponse = userService.getUsers(page, size, search, status);
        return ResponseEntity.ok().body(pageResponse);
    }

    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponseDTO> registerNewUser(@Valid @RequestBody UserRegisterDTO dto) {
        UserRegisterResponseDTO userRegisterResponseDTO =  userService.registerUser(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userRegisterResponseDTO);
    }


    @PutMapping("/{id}")
    public ResponseEntity<UserRegisterResponseDTO> updateUser(
            @Valid @RequestBody UserUpdateDTO dto,
            @PathVariable() Long id
            ){

        UserRegisterResponseDTO userRegisterResponseDTO = userService.updateUser(dto,id);
        return ResponseEntity.ok().body(userRegisterResponseDTO);
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiMessageDTO> setActive(
            @PathVariable() Long id,
            @RequestParam() boolean status
    ){
        ApiMessageDTO response = userService.setActive(id,status);
        return ResponseEntity.ok().body(response);
    }

}
