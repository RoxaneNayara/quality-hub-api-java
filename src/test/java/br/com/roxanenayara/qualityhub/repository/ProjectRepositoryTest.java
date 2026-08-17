package br.com.roxanenayara.qualityhub.repository;

import br.com.roxanenayara.qualityhub.model.Project;
import br.com.roxanenayara.qualityhub.model.ProjectStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProjectRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void shouldSaveProject() {
        Project project = new Project(
                "Projeto de teste",
                "Projeto usado para testar persistência",
                ProjectStatus.PLANNED
        );

        Project savedProject = projectRepository.save(project);

        assertThat(savedProject.getId()).isNotNull();
        assertThat(savedProject.getName()).isEqualTo("Projeto de teste");
        assertThat(savedProject.getDescription())
                .isEqualTo("Projeto usado para testar persistência");
        assertThat(savedProject.getStatus())
                .isEqualTo(ProjectStatus.PLANNED);
    }

    @Test
    void shouldFindProjectById() {
        Project project = new Project(
                "Projeto de consulta",
                "Projeto usado para testar busca por ID",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        Project foundProject = projectRepository
                .findById(savedProject.getId())
                .orElseThrow();

        assertThat(foundProject.getId()).isEqualTo(savedProject.getId());
        assertThat(foundProject.getName()).isEqualTo("Projeto de consulta");
        assertThat(foundProject.getDescription())
                .isEqualTo("Projeto usado para testar busca por ID");
        assertThat(foundProject.getStatus())
                .isEqualTo(ProjectStatus.ACTIVE);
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

        projectRepository.save(firstProject);
        projectRepository.save(secondProject);

        var projects = projectRepository.findAll();

        assertThat(projects).hasSize(2);

        assertThat(projects)
                .extracting(Project::getName)
                .containsExactlyInAnyOrder(
                        "Projeto 1",
                        "Projeto 2"
                );
    }

    @Test
    void shouldUpdateProject() {
        Project project = new Project(
                "Projeto original",
                "Descrição original",
                ProjectStatus.PLANNED
        );

        Project savedProject = projectRepository.save(project);

        savedProject.update(
                "Projeto atualizado",
                "Descrição atualizada",
                ProjectStatus.COMPLETED
        );

        Project updatedProject = projectRepository.save(savedProject);

        assertThat(updatedProject.getId()).isEqualTo(savedProject.getId());
        assertThat(updatedProject.getName()).isEqualTo("Projeto atualizado");
        assertThat(updatedProject.getDescription())
                .isEqualTo("Descrição atualizada");
        assertThat(updatedProject.getStatus())
                .isEqualTo(ProjectStatus.COMPLETED);
    }

    @Test
    void shouldDeleteProject() {
        Project project = new Project(
                "Projeto para exclusão",
                "Projeto usado para testar exclusão",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        projectRepository.delete(savedProject);

        var deletedProject = projectRepository.findById(savedProject.getId());

        assertThat(deletedProject).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenProjectDoesNotExist() {
        var project = projectRepository.findById(999L);

        assertThat(project).isEmpty();
    }

}