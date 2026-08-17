package br.com.roxanenayara.qualityhub.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.roxanenayara.qualityhub.dto.ProjectResponse;

import br.com.roxanenayara.qualityhub.model.Project;
import br.com.roxanenayara.qualityhub.model.ProjectStatus;
import br.com.roxanenayara.qualityhub.repository.ProjectRepository;
import br.com.roxanenayara.qualityhub.exception.ProjectNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.never;

import br.com.roxanenayara.qualityhub.dto.ProjectRequest;
import org.mockito.ArgumentCaptor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void shouldFindProjectById() {
        Project project = new Project(
                "Projeto de teste",
                "Projeto usado para testar a service",
                ProjectStatus.ACTIVE
        );

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        var result = projectService.findById(1L);

        assertThat(result.name()).isEqualTo("Projeto de teste");
        assertThat(result.description())
                .isEqualTo("Projeto usado para testar a service");
        assertThat(result.status())
                .isEqualTo(ProjectStatus.ACTIVE);
    }

    @Test
    void shouldThrowExceptionWhenProjectDoesNotExist() {
        when(projectRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.findById(999L))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Projeto não encontrado para o ID: 999");
    }

    @Test
    void shouldListProjects() {
        Project firstProject = new Project(
                "Projeto 1",
                "Primeiro projeto da listagem",
                ProjectStatus.PLANNED
        );

        Project secondProject = new Project(
                "Projeto 2",
                "Segundo projeto da listagem",
                ProjectStatus.ACTIVE
        );

        when(projectRepository.findAll())
                .thenReturn(List.of(firstProject, secondProject));

        var result = projectService.listAll();

        assertThat(result).hasSize(2);

        assertThat(result)
                .extracting(ProjectResponse::name)
                .containsExactlyInAnyOrder(
                        "Projeto 1",
                        "Projeto 2"
                );
    }

    @Test
    void shouldCreateProject() {
        ProjectRequest request = new ProjectRequest(
                "Projeto novo",
                "Projeto usado para testar criação na service",
                ProjectStatus.PLANNED
        );

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = projectService.create(request);

        assertThat(result.name()).isEqualTo("Projeto novo");
        assertThat(result.description())
                .isEqualTo("Projeto usado para testar criação na service");
        assertThat(result.status())
                .isEqualTo(ProjectStatus.PLANNED);

        ArgumentCaptor<Project> projectCaptor =
                ArgumentCaptor.forClass(Project.class);

        verify(projectRepository).save(projectCaptor.capture());

        Project savedProject = projectCaptor.getValue();

        assertThat(savedProject.getName()).isEqualTo("Projeto novo");
        assertThat(savedProject.getDescription())
                .isEqualTo("Projeto usado para testar criação na service");
        assertThat(savedProject.getStatus())
                .isEqualTo(ProjectStatus.PLANNED);
    }

    @Test
    void shouldUpdateProject() {
        Project existingProject = new Project(
                "Projeto original",
                "Descrição original",
                ProjectStatus.PLANNED
        );

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(existingProject));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjectRequest request = new ProjectRequest(
                "Projeto atualizado",
                "Descrição atualizada",
                ProjectStatus.COMPLETED
        );

        var result = projectService.update(1L, request);

        assertThat(result.name()).isEqualTo("Projeto atualizado");
        assertThat(result.description()).isEqualTo("Descrição atualizada");
        assertThat(result.status()).isEqualTo(ProjectStatus.COMPLETED);

        verify(projectRepository).findById(1L);
        verify(projectRepository).save(existingProject);

        assertThat(existingProject.getName()).isEqualTo("Projeto atualizado");
        assertThat(existingProject.getDescription()).isEqualTo("Descrição atualizada");
        assertThat(existingProject.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentProject() {
        when(projectRepository.findById(999L))
                .thenReturn(Optional.empty());

        ProjectRequest request = new ProjectRequest(
                "Projeto atualizado",
                "Tentativa de atualização",
                ProjectStatus.COMPLETED
        );

        assertThatThrownBy(() -> projectService.update(999L, request))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Projeto não encontrado para o ID: 999");

        verify(projectRepository).findById(999L);

        verify(projectRepository, never())
                .save(any(Project.class));
    }

    @Test
    void shouldDeleteProject() {
        Project existingProject = new Project(
                "Projeto para exclusão",
                "Projeto usado para testar exclusão na service",
                ProjectStatus.ACTIVE
        );

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(existingProject));

        projectService.delete(1L);

        verify(projectRepository).findById(1L);
        verify(projectRepository).delete(existingProject);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentProject() {
        when(projectRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.delete(999L))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Projeto não encontrado para o ID: 999");

        verify(projectRepository).findById(999L);

        verify(projectRepository, never())
                .delete(any(Project.class));
    }

}