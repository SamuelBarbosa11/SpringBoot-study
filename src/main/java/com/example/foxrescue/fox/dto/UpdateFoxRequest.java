package com.example.foxrescue.fox.dto;

import com.example.foxrescue.fox.domain.FoxSpecies;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateFoxRequest(
        @NotBlank(message = "Informe o nome da raposa.")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
        String name,

        @NotNull(message = "Informe a espécie.")
        FoxSpecies species,

        @NotNull(message = "Informe a idade em meses.")
        @Min(value = 0, message = "A idade não pode ser negativa.")
        @Max(value = 480, message = "A idade deve ser de até 480 meses.")
        Integer ageMonths
) {
}
