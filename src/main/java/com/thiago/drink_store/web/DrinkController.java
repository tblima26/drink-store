package com.thiago.drink_store.web;

import java.math.BigDecimal;
import java.net.URI;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.thiago.drink_store.application.DrinkService;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.DrinkSortField;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.infrastructure.config.OpenApiConfig;
import com.thiago.drink_store.web.dto.DrinkRequest;
import com.thiago.drink_store.web.dto.DrinkResponse;
import com.thiago.drink_store.web.dto.DrinkUpdateRequest;
import com.thiago.drink_store.web.dto.StockMovementRequest;
import com.thiago.drink_store.web.dto.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/drinks")
@Tag(name = "Bebidas", description = "Catálogo de bebidas da loja")
public class DrinkController {

    private final DrinkService drinkService;

    public DrinkController(DrinkService drinkService) {
        this.drinkService = drinkService;
    }

    @GetMapping
    @Operation(summary = "Lista bebidas", description = "Lista paginada, com filtros e ordenação opcionais.")
    @ApiResponse(responseCode = "200", description = "Página de bebidas")
    @ApiResponse(responseCode = "400", description = "Parâmetro inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PageResponse<DrinkResponse> list(
            @Parameter(description = "Parte do nome (sem diferenciar maiúsculas)", example = "coca")
            @RequestParam(required = false) String name,
            @Parameter(description = "Preço mínimo", example = "4.00")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Preço máximo", example = "10.00")
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "true = só com estoque; false = só sem estoque")
            @RequestParam(required = false) Boolean inStock,
            @Parameter(description = "Página, começando em 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página (1 a 100)")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo de ordenação: name, price, stock, createdAt ou updatedAt")
            @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Direção: asc ou desc")
            @RequestParam(defaultValue = "asc") String direction) {

        DrinkFilter filter = new DrinkFilter(name, minPrice, maxPrice, inStock);
        PageQuery pageQuery = new PageQuery(page, size, DrinkSortField.fromApiName(sort), isAscending(direction));
        return PageResponse.from(drinkService.search(filter, pageQuery), DrinkResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma bebida pelo id")
    @ApiResponse(responseCode = "200", description = "Bebida encontrada")
    @ApiResponse(responseCode = "404", description = "Bebida não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public DrinkResponse get(@PathVariable String id) {
        return DrinkResponse.from(drinkService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra uma bebida", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "201", description = "Bebida cadastrada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Já existe bebida com esse nome", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<DrinkResponse> create(@Valid @RequestBody DrinkRequest request) {
        DrinkResponse created = DrinkResponse.from(drinkService.create(
                request.name(), request.description(), request.price(), request.stock()));
        return ResponseEntity.created(URI.create("/api/drinks/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza nome, descrição e preço (o estoque muda só por movimentação)", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "200", description = "Bebida atualizada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado", content = @Content)
    @ApiResponse(responseCode = "404", description = "Bebida não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Já existe outra bebida com esse nome", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public DrinkResponse update(@PathVariable String id, @Valid @RequestBody DrinkUpdateRequest request) {
        return DrinkResponse.from(drinkService.update(id, request.name(), request.description(), request.price()));
    }

    @PostMapping("/{id}/movements")
    @Operation(summary = "Registra uma entrada (IN) ou saída (OUT) de estoque",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "200", description = "Movimentação registrada; devolve a bebida com o estoque novo")
    @ApiResponse(responseCode = "400", description = "Tipo ou quantidade inválidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado", content = @Content)
    @ApiResponse(responseCode = "404", description = "Bebida não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Saída maior que o estoque disponível", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public DrinkResponse moveStock(@PathVariable String id, @Valid @RequestBody StockMovementRequest request) {
        return DrinkResponse.from(drinkService.moveStock(id, request.type(), request.quantity()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma bebida", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "204", description = "Bebida excluída")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido ou expirado", content = @Content)
    @ApiResponse(responseCode = "404", description = "Bebida não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable String id) {
        drinkService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static boolean isAscending(String direction) {
        if ("asc".equalsIgnoreCase(direction)) {
            return true;
        }
        if ("desc".equalsIgnoreCase(direction)) {
            return false;
        }
        throw new IllegalArgumentException("Direção inválida: '" + direction + "'. Use asc ou desc");
    }
}
