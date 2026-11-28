package com.example.demo.controller;


import com.example.demo.dto.CabinetView;
import com.example.demo.dto.PatientSearchType;
import com.example.demo.dto.SearchPatientMiniCabinetView;
import com.example.demo.entity.Patient;
import com.example.demo.repository.PatientRepository;
import com.example.demo.service.CabinetService;
import com.example.demo.service.SearchRegistrarService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class RegistrarApiController {

    private final CabinetService cabinetService;
    private final SearchRegistrarService searchRegistrarService;

    public RegistrarApiController(CabinetService cabinetService, SearchRegistrarService searchRegistrarService) {
        this.cabinetService = cabinetService;
        this.searchRegistrarService = searchRegistrarService;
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

    @PreAuthorize("hasRole('REGISTRAR')")
    @GetMapping("/api/registrar/patients/search")
    public SearchPatientMiniCabinetView startSearch(@RequestParam("oms") String oms, Authentication authentication){

        String registrarLogin = authentication.getName();
        Long searchPatientId;

        try {
            searchPatientId = searchRegistrarService.getSearchPatientId(
                    registrarLogin, PatientSearchType.OMS, oms);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, exception.getMessage());
        }

        return searchRegistrarService.getPatientCabinetView(registrarLogin, searchPatientId);
    }


}
