package com.example.demo.controller;


import com.example.demo.dto.CabinetView;
import com.example.demo.service.CabinetService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegistrarApiController {

    private final CabinetService cabinetService;

    public RegistrarApiController(CabinetService cabinetService) {
        this.cabinetService = cabinetService;
    }

    @PreAuthorize("hasRole('REGISTRAR')")
    @GetMapping("/api/registrar/me")
    public CabinetView getCabinetDTO(Authentication authentication){

        return cabinetService.generateCabinetDto(authentication.getName());
    }

    @GetMapping("/api/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }


}
