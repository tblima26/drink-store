package com.thiago.drink_store.domain.model;

import java.time.LocalDate;

/** Números do dashboard: o estoque de agora e o que entrou e saiu no período [from, to]. */
public record DashboardSummary(InventoryTotals inventory, LocalDate from, LocalDate to, MovementTotals movements) {
}
