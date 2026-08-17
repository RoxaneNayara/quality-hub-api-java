package br.com.roxanenayara.qualityhub.repository;

import br.com.roxanenayara.qualityhub.model.Project;
import br.com.roxanenayara.qualityhub.model.ProjectStatus;
import br.com.roxanenayara.qualityhub.model.TestCase;
import br.com.roxanenayara.qualityhub.model.TestCasePriority;
import br.com.roxanenayara.qualityhub.model.TestCaseStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TestCaseRepositoryTest {

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void shouldSaveTestCaseAssociatedWithProject() {

        Project project = new Project(
                "Quality Hub",
                "Projeto para gestão de qualidade",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        TestCase testCase = new TestCase(
                null,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                savedProject
        );

        TestCase savedTestCase = testCaseRepository.save(testCase);

        assertThat(savedTestCase.getId()).isNotNull();
        assertThat(savedTestCase.getProject()).isNotNull();
        assertThat(savedTestCase.getProject().getId())
                .isEqualTo(savedProject.getId());
    }

    @Test
    void shouldFindTestCaseById() {

        Project project = new Project(
                "Quality Hub",
                "Projeto para gestão de qualidade",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        TestCase testCase = new TestCase(
                null,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                savedProject
        );

        TestCase savedTestCase = testCaseRepository.save(testCase);

        TestCase foundTestCase = testCaseRepository.findById(savedTestCase.getId())
                .orElseThrow();

        assertThat(foundTestCase.getId()).isEqualTo(savedTestCase.getId());
        assertThat(foundTestCase.getTitle()).isEqualTo("Login com usuário válido");
        assertThat(foundTestCase.getProject().getId())
                .isEqualTo(savedProject.getId());
    }

    @Test
    void shouldListAllTestCases() {

        Project project = new Project(
                "Quality Hub",
                "Projeto para gestão de qualidade",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        TestCase firstTestCase = new TestCase(
                null,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                savedProject
        );

        TestCase secondTestCase = new TestCase(
                null,
                "Login com senha inválida",
                "Validar tentativa de login com senha inválida",
                TestCasePriority.MEDIUM,
                TestCaseStatus.DRAFT,
                savedProject
        );

        testCaseRepository.save(firstTestCase);
        testCaseRepository.save(secondTestCase);

        var testCases = testCaseRepository.findAll();

        assertThat(testCases).hasSize(2);
        assertThat(testCases)
                .extracting(TestCase::getTitle)
                .containsExactlyInAnyOrder(
                        "Login com usuário válido",
                        "Login com senha inválida"
                );
    }

    @Test
    void shouldUpdateTestCase() {

        Project project = new Project(
                "Quality Hub",
                "Projeto para gestão de qualidade",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        TestCase testCase = new TestCase(
                null,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.MEDIUM,
                TestCaseStatus.DRAFT,
                savedProject
        );

        TestCase savedTestCase = testCaseRepository.save(testCase);

        savedTestCase.setTitle("Login com usuário válido - atualizado");
        savedTestCase.setDescription("Validar login após atualização do cenário");
        savedTestCase.setPriority(TestCasePriority.HIGH);
        savedTestCase.setStatus(TestCaseStatus.READY);

        TestCase updatedTestCase = testCaseRepository.save(savedTestCase);

        assertThat(updatedTestCase.getId()).isEqualTo(savedTestCase.getId());
        assertThat(updatedTestCase.getTitle())
                .isEqualTo("Login com usuário válido - atualizado");
        assertThat(updatedTestCase.getDescription())
                .isEqualTo("Validar login após atualização do cenário");
        assertThat(updatedTestCase.getPriority()).isEqualTo(TestCasePriority.HIGH);
        assertThat(updatedTestCase.getStatus()).isEqualTo(TestCaseStatus.READY);
        assertThat(updatedTestCase.getProject().getId())
                .isEqualTo(savedProject.getId());
    }

    @Test
    void shouldDeleteTestCase() {

        Project project = new Project(
                "Quality Hub",
                "Projeto para gestão de qualidade",
                ProjectStatus.ACTIVE
        );

        Project savedProject = projectRepository.save(project);

        TestCase testCase = new TestCase(
                null,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                savedProject
        );

        TestCase savedTestCase = testCaseRepository.save(testCase);

        testCaseRepository.delete(savedTestCase);

        assertThat(testCaseRepository.findById(savedTestCase.getId()))
                .isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenTestCaseDoesNotExist() {

        var result = testCaseRepository.findById(999L);

        assertThat(result).isEmpty();
    }
}
