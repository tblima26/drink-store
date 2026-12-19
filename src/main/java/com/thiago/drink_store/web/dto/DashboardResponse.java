package com.thiago.drink_store.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.thiago.drink_store.domain.model.DashboardSummary;

import io.swagger.v3.oas.annotations.media.Schema;

/** JSON do dashboard. */
@Schema(description = "Resumo do estoque e das movimentações no período")
public record DashboardResponse(
        @Schema(description = "Bebidas cadastradas", example = "42") long totalProducts,
        @Schema(description = "Soma do estoque de todas as bebidas", example = "3150") long totalUnits,
        @Schema(description = "Soma de preço × estoque", example = "18750.00") BigDecimal totalStockValue,
        @Schema(description = "Bebidas com estoque zero", example = "3") long outOfStock,
        @Schema(description = "Período considerado em entries e exits") Period period,
        @Schema(description = "Unidades que entraram no período", example = "1200") long entries,
        @Schema(description = "Unidades que saíram no período", example = "850") long exits) {

    public record Period(
            @Schema(example = "2026-12-01") LocalDate from,
            @Schema(example = "2026-12-31") LocalDate to) {
    }

    public static DashboardResponse from(DashboardSummary summary) {
        return new DashboardResponse(
                summary.inventory().products(),
                summary.inventory().units(),
                summary.inventory().value(),
                summary.inventory().outOfStock(),
                new Period(summary.from(), summary.to()),
                summary.movements().entries(),
                summary.movements().exits());
    }
}
