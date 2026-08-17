package br.com.roxanenayara.qualityhub.dto;

import br.com.roxanenayara.qualityhub.model.ProjectStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequest(

        @NotBlank(message = "O nome do projeto é obrigatório.")
        @Size(
                max = 100,
                message = "O nome do projeto deve ter no máximo 100 caracteres."
        )
        String name,

        @NotBlank(message = "A descrição do projeto é obrigatória.")
        @Size(
                max = 500,
                message = "A descrição do projeto deve ter no máximo 500 caracteres."
        )
        String description,

        @NotNull(message = "O status do projeto é obrigatório.")
        ProjectStatus status

) {
}

