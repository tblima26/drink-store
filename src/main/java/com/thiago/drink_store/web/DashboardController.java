package com.thiago.drink_store.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.thiago.drink_store.application.DashboardService;
import com.thiago.drink_store.web.dto.DashboardResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Números do estoque para o painel")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Resumo do estoque e das entradas e saídas no período")
    @ApiResponse(responseCode = "200", description = "Resumo calculado")
    @ApiResponse(responseCode = "400", description = "Data inválida ou período invertido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public DashboardResponse summary(
            @Parameter(description = "Primeiro dia (AAAA-MM-DD). Padrão: dia 1 do mês atual", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Último dia, inclusive (AAAA-MM-DD). Padrão: hoje", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return DashboardResponse.from(dashboardService.summary(from, to));
    }
}
