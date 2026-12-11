package com.clinicamedicalduarte.sociospro.shareholders.controller;

import com.clinicamedicalduarte.sociospro.shareholders.record.ShareholderRequestDTO;
import com.clinicamedicalduarte.sociospro.shareholders.record.ShareholderResponseDTO;
import com.clinicamedicalduarte.sociospro.shareholders.service.ShareholderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companies/{company_id}/shareholders")
@RequiredArgsConstructor
public class ShareholderController {

    private final ShareholderService shareholderService;

    @PostMapping
    public ResponseEntity<ShareholderResponseDTO> registerShareholder(
            @PathVariable(name = "company_id") Long companyId,
            @Valid @RequestBody ShareholderRequestDTO dto
    ){
        ShareholderResponseDTO shareholderResponseDTO = shareholderService.registerShareholder(companyId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(shareholderResponseDTO);
    }
}
