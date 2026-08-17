package br.com.roxanenayara.qualityhub.controller;

import br.com.roxanenayara.qualityhub.exception.ProjectNotFoundException;

import br.com.roxanenayara.qualityhub.dto.ProjectResponse;
import br.com.roxanenayara.qualityhub.model.ProjectStatus;
import br.com.roxanenayara.qualityhub.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.roxanenayara.qualityhub.dto.ProjectRequest;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.http.MediaType;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import java.util.List;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void shouldReturnProjectById() throws Exception {
        ProjectResponse response = new ProjectResponse(
                1L,
                "Projeto de teste",
                "Projeto usado para testar o controller",
                ProjectStatus.ACTIVE
        );

        when(projectService.findById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Projeto de teste"))
                .andExpect(jsonPath("$.description")
                        .value("Projeto usado para testar o controller"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldReturnNotFoundWhenProjectDoesNotExist() throws Exception {
        when(projectService.findById(999L))
                .thenThrow(new ProjectNotFoundException(999L));

        mockMvc.perform(get("/api/projects/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Projeto não encontrado para o ID: 999"))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/999"));
    }

    @Test
    void shouldListProjects() throws Exception {
        ProjectResponse firstProject = new ProjectResponse(
                1L,
                "Projeto 1",
                "Primeiro projeto da listagem",
                ProjectStatus.PLANNED
        );

        ProjectResponse secondProject = new ProjectResponse(
                2L,
                "Projeto 2",
                "Segundo projeto da listagem",
                ProjectStatus.ACTIVE
        );

        when(projectService.listAll())
                .thenReturn(List.of(firstProject, secondProject));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Projeto 1"))
                .andExpect(jsonPath("$[0].description")
                        .value("Primeiro projeto da listagem"))
                .andExpect(jsonPath("$[0].status").value("PLANNED"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Projeto 2"))
                .andExpect(jsonPath("$[1].description")
                        .value("Segundo projeto da listagem"))
                .andExpect(jsonPath("$[1].status").value("ACTIVE"));
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoProjects() throws Exception {
        when(projectService.listAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldCreateProject() throws Exception {
        ProjectRequest request = new ProjectRequest(
                "Projeto novo",
                "Projeto criado pelo controller",
                ProjectStatus.PLANNED
        );

        ProjectResponse response = new ProjectResponse(
                1L,
                "Projeto novo",
                "Projeto criado pelo controller",
                ProjectStatus.PLANNED
        );

        when(projectService.create(request))
                .thenReturn(response);

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Projeto novo"))
                .andExpect(jsonPath("$.description")
                        .value("Projeto criado pelo controller"))
                .andExpect(jsonPath("$.status").value("PLANNED"));
    }

    @Test
    void shouldReturnBadRequestWhenNameIsMissing() throws Exception {
        ProjectRequest request = new ProjectRequest(
                null,
                "Projeto sem nome",
                ProjectStatus.PLANNED
        );

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Existem campos inválidos na requisição."))
                .andExpect(jsonPath("$.fields.name")
                        .value("O nome do projeto é obrigatório."));

        verify(projectService, never())
                .create(any(ProjectRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenDescriptionIsMissing() throws Exception {
        ProjectRequest request = new ProjectRequest(
                "Projeto sem descrição",
                null,
                ProjectStatus.PLANNED
        );

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Existem campos inválidos na requisição."))
                .andExpect(jsonPath("$.fields.description")
                        .value("A descrição do projeto é obrigatória."));

        verify(projectService, never())
                .create(any(ProjectRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenStatusIsMissing() throws Exception {
        ProjectRequest request = new ProjectRequest(
                "Projeto sem status",
                "Teste de campo obrigatório",
                null
        );

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Existem campos inválidos na requisição."))
                .andExpect(jsonPath("$.fields.status")
                        .value("O status do projeto é obrigatório."));

        verify(projectService, never())
                .create(any(ProjectRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenNameExceedsMaximumLength() throws Exception {
        ProjectRequest request = new ProjectRequest(
                "A".repeat(101),
                "Projeto com nome acima do limite permitido",
                ProjectStatus.PLANNED
        );

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Existem campos inválidos na requisição."))
                .andExpect(jsonPath("$.fields.name")
                        .value("O nome do projeto deve ter no máximo 100 caracteres."));

        verify(projectService, never())
                .create(any(ProjectRequest.class));
    }

    @Test
    void shouldUpdateProject() throws Exception {
        ProjectRequest request = new ProjectRequest(
                "Projeto atualizado",
                "Projeto atualizado pelo controller",
                ProjectStatus.COMPLETED
        );

        ProjectResponse response = new ProjectResponse(
                1L,
                "Projeto atualizado",
                "Projeto atualizado pelo controller",
                ProjectStatus.COMPLETED
        );

        when(projectService.update(1L, request))
                .thenReturn(response);

        mockMvc.perform(put("/api/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Projeto atualizado"))
                .andExpect(jsonPath("$.description")
                        .value("Projeto atualizado pelo controller"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonexistentProject() throws Exception {
        ProjectRequest request = new ProjectRequest(
                "Projeto atualizado",
                "Tentativa de atualização",
                ProjectStatus.COMPLETED
        );

        when(projectService.update(999L, request))
                .thenThrow(new ProjectNotFoundException(999L));

        mockMvc.perform(put("/api/projects/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Projeto não encontrado para o ID: 999"))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/999"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingProjectWithInvalidBody() throws Exception {
        ProjectRequest request = new ProjectRequest(
                null,
                "Tentativa de atualização inválida",
                ProjectStatus.ACTIVE
        );

        mockMvc.perform(put("/api/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Existem campos inválidos na requisição."))
                .andExpect(jsonPath("$.fields.name")
                        .value("O nome do projeto é obrigatório."));

        verify(projectService, never())
                .update(any(Long.class), any(ProjectRequest.class));
    }

    @Test
    void shouldDeleteProject() throws Exception {
        mockMvc.perform(delete("/api/projects/1"))
                .andExpect(status().isNoContent());

        verify(projectService).delete(1L);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonexistentProject() throws Exception {
        doThrow(new ProjectNotFoundException(999L))
                .when(projectService)
                .delete(999L);

        mockMvc.perform(delete("/api/projects/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Projeto não encontrado para o ID: 999"))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/999"));

        verify(projectService).delete(999L);
    }

    @Test
    void shouldReturnBadRequestWhenProjectIdIsZero() throws Exception {
        when(projectService.findById(0L))
                .thenThrow(new IllegalArgumentException(
                        "O ID do projeto deve ser maior que zero."
                ));

        mockMvc.perform(get("/api/projects/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("O ID do projeto deve ser maior que zero."))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/0"));
    }

    @Test
    void shouldReturnBadRequestWhenProjectIdIsNegative() throws Exception {
        when(projectService.findById(-1L))
                .thenThrow(new IllegalArgumentException(
                        "O ID do projeto deve ser maior que zero."
                ));

        mockMvc.perform(get("/api/projects/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("O ID do projeto deve ser maior que zero."))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/-1"));
    }

    @Test
    void shouldReturnBadRequestWhenProjectIdIsDecimal() throws Exception {
        mockMvc.perform(get("/api/projects/1.5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("O ID do projeto deve ser um número inteiro."))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/1.5"));

        verify(projectService, never())
                .findById(anyLong());
    }

    @Test
    void shouldReturnBadRequestWhenProjectIdIsText() throws Exception {
        mockMvc.perform(get("/api/projects/uva"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("O ID do projeto deve ser um número inteiro."))
                .andExpect(jsonPath("$.path")
                        .value("/api/projects/uva"));

        verify(projectService, never())
                .findById(anyLong());
    }

    @Test
    void shouldCreateProjectWhenNameHasMaximumLength() throws Exception {
        String nameWith100Characters = "A".repeat(100);

        ProjectRequest request = new ProjectRequest(
                nameWith100Characters,
                "Projeto com nome no limite permitido",
                ProjectStatus.PLANNED
        );

        ProjectResponse response = new ProjectResponse(
                1L,
                nameWith100Characters,
                "Projeto com nome no limite permitido",
                ProjectStatus.PLANNED
        );

        when(projectService.create(request))
                .thenReturn(response);

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value(nameWith100Characters))
                .andExpect(jsonPath("$.description")
                        .value("Projeto com nome no limite permitido"))
                .andExpect(jsonPath("$.status").value("PLANNED"));

        verify(projectService).create(request);
    }

}