package br.com.roxanenayara.qualityhub.dto;

import br.com.roxanenayara.qualityhub.model.ProjectStatus;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        ProjectStatus status
) {
}
