package com.desafio.licencas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import com.desafio.licencas.dto.DashboardResponse;
import com.desafio.licencas.service.LicencaService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    private final LicencaService licencaService;
    public DashboardController(LicencaService licencaService) {
        this.licencaService = licencaService;
    }
    @GetMapping
    public DashboardResponse obterDashboard() {
        return licencaService.obterDashboard();
    }
}
