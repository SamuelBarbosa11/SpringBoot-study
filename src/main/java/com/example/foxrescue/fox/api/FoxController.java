package com.example.foxrescue.fox.api;

import com.example.foxrescue.fox.dto.CreateFoxRequest;
import com.example.foxrescue.fox.dto.FoxResponse;
import com.example.foxrescue.fox.dto.UpdateFoxRequest;
import com.example.foxrescue.fox.service.FoxService;
import com.example.foxrescue.shared.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/foxes")
@Tag(name = "Raposas", description = "Cadastro e consulta de raposas resgatadas")
public class FoxController {

    private final FoxService foxService;

    public FoxController(FoxService foxService) {
        this.foxService = foxService;
    }

    @Operation(summary = "Cadastrar uma raposa resgatada")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Raposa cadastrada",
                    content = @Content(schema = @Schema(implementation = FoxResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados enviados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))
            )
    })
    @PostMapping
    public ResponseEntity<FoxResponse> register(@Valid @RequestBody CreateFoxRequest request) {
        FoxResponse created = foxService.register(request);
        return ResponseEntity.created(URI.create("/api/foxes/" + created.id())).body(created);
    }

    @Operation(summary = "Listar raposas cadastradas")
    @GetMapping
    public List<FoxResponse> findAll() {
        return foxService.findAll();
    }

    @Operation(summary = "Buscar uma raposa pelo identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Raposa encontrada"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Raposa não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))
            )
    })
    @GetMapping("/{id}")
    public FoxResponse findById(@PathVariable Long id) {
        return foxService.findById(id);
    }

    @Operation(summary = "Atualizar os dados de uma raposa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados da raposa atualizados"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados enviados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Raposa não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))
            )
    })
    @PutMapping("/{id}")
    public FoxResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFoxRequest request
    ) {
        return foxService.update(id, request);
    }

    @Operation(summary = "Excluir uma raposa")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Raposa excluída"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Raposa não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        foxService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
