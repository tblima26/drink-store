package com.thiago.drink_store.web.dto;

import java.util.List;
import java.util.function.Function;

import com.thiago.drink_store.domain.model.PageResult;

import io.swagger.v3.oas.annotations.media.Schema;

/** Uma página de resultados, no formato devolvido pela API. */
@Schema(description = "Página de resultados")
public record PageResponse<T>(
        @Schema(description = "Itens desta página") List<T> content,
        @Schema(description = "Número da página (começa em 0)", example = "0") int page,
        @Schema(description = "Itens por página", example = "20") int size,
        @Schema(description = "Total de itens encontrados", example = "42") long totalElements,
        @Schema(description = "Total de páginas", example = "3") int totalPages) {

    public static <D, T> PageResponse<T> from(PageResult<D> result, Function<D, T> mapper) {
        PageResult<T> mapped = result.map(mapper);
        return new PageResponse<>(mapped.content(), mapped.page(), mapped.size(),
                mapped.totalElements(), mapped.totalPages());
    }
}
