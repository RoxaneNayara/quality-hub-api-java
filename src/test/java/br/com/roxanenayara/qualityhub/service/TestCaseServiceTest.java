package br.com.roxanenayara.qualityhub.service;

import br.com.roxanenayara.qualityhub.dto.TestCaseRequest;
import br.com.roxanenayara.qualityhub.dto.TestCaseResponse;
import br.com.roxanenayara.qualityhub.model.Project;
import br.com.roxanenayara.qualityhub.model.TestCase;
import br.com.roxanenayara.qualityhub.model.TestCasePriority;
import br.com.roxanenayara.qualityhub.model.TestCaseStatus;
import br.com.roxanenayara.qualityhub.repository.ProjectRepository;
import br.com.roxanenayara.qualityhub.repository.TestCaseRepository;
import br.com.roxanenayara.qualityhub.exception.ProjectNotFoundException;
import br.com.roxanenayara.qualityhub.exception.TestCaseNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestCaseServiceTest {

    @Mock
    private TestCaseRepository testCaseRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private TestCaseService testCaseService;

    @Test
    void shouldCreateTestCaseWhenProjectExists() {

        Project project = mock(Project.class);

        when(project.getId()).thenReturn(1L);

        TestCaseRequest request = new TestCaseRequest(
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                1L
        );

        TestCase savedTestCase = new TestCase(
                10L,
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                project
        );

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(testCaseRepository.save(any(TestCase.class)))
                .thenReturn(savedTestCase);

        TestCaseResponse response = testCaseService.create(request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getTitle()).isEqualTo("Login com usuário válido");
        assertThat(response.getPriority()).isEqualTo(TestCasePriority.HIGH);
        assertThat(response.getStatus()).isEqualTo(TestCaseStatus.READY);
        assertThat(response.getProjectId()).isEqualTo(1L);

        verify(projectRepository).findById(1L);
        verify(testCaseRepository).save(any(TestCase.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingTestCaseWithNonexistentProject() {

        TestCaseRequest request = new TestCaseRequest(
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                999L
        );

        when(projectRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.create(request))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Projeto não encontrado para o ID: 999");

        verify(projectRepository).findById(999L);
        verify(testCaseRepository, never()).save(any(TestCase.class));
    }

    @Test
    void shouldFindTestCaseByIdWhenExists() {

        Project project = mock(Project.class);
        when(project.getId()).thenReturn(1L);

        TestCase testCase = new TestCase(
                10L,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                project
        );

        when(testCaseRepository.findById(10L))
                .thenReturn(Optional.of(testCase));

        TestCaseResponse response = testCaseService.findById(10L);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getTitle()).isEqualTo("Login com usuário válido");
        assertThat(response.getDescription())
                .isEqualTo("Validar login com credenciais válidas");
        assertThat(response.getPriority()).isEqualTo(TestCasePriority.HIGH);
        assertThat(response.getStatus()).isEqualTo(TestCaseStatus.READY);
        assertThat(response.getProjectId()).isEqualTo(1L);

        verify(testCaseRepository).findById(10L);
    }

    @Test
    void shouldThrowExceptionWhenTestCaseDoesNotExist() {

        when(testCaseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.findById(999L))
                .isInstanceOf(TestCaseNotFoundException.class)
                .hasMessage("Caso de teste não encontrado para o ID: 999");

        verify(testCaseRepository).findById(999L);
    }

    @Test
    void shouldListAllTestCases() {

        Project project = mock(Project.class);
        when(project.getId()).thenReturn(1L);

        TestCase firstTestCase = new TestCase(
                10L,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                project
        );

        TestCase secondTestCase = new TestCase(
                11L,
                "Login com senha inválida",
                "Validar tentativa de login com senha inválida",
                TestCasePriority.MEDIUM,
                TestCaseStatus.DRAFT,
                project
        );

        when(testCaseRepository.findAll())
                .thenReturn(List.of(firstTestCase, secondTestCase));

        List<TestCaseResponse> responses = testCaseService.listAll();

        assertThat(responses).hasSize(2);

        assertThat(responses)
                .extracting(TestCaseResponse::getTitle)
                .containsExactlyInAnyOrder(
                        "Login com usuário válido",
                        "Login com senha inválida"
                );

        assertThat(responses)
                .extracting(TestCaseResponse::getProjectId)
                .containsOnly(1L);

        verify(testCaseRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoTestCasesExist() {

        when(testCaseRepository.findAll())
                .thenReturn(List.of());

        List<TestCaseResponse> responses = testCaseService.listAll();

        assertThat(responses).isEmpty();

        verify(testCaseRepository).findAll();
    }

    @Test
    void shouldUpdateTestCaseWhenTestCaseAndProjectExist() {

        Project project = mock(Project.class);
        when(project.getId()).thenReturn(2L);

        TestCase existingTestCase = new TestCase(
                10L,
                "Login antigo",
                "Descrição antiga",
                TestCasePriority.MEDIUM,
                TestCaseStatus.DRAFT,
                project
        );

        TestCaseRequest request = new TestCaseRequest(
                "Login atualizado",
                "Descrição atualizada",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                2L
        );

        when(testCaseRepository.findById(10L))
                .thenReturn(Optional.of(existingTestCase));

        when(projectRepository.findById(2L))
                .thenReturn(Optional.of(project));

        when(testCaseRepository.save(existingTestCase))
                .thenReturn(existingTestCase);

        TestCaseResponse response = testCaseService.update(10L, request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getTitle()).isEqualTo("Login atualizado");
        assertThat(response.getDescription()).isEqualTo("Descrição atualizada");
        assertThat(response.getPriority()).isEqualTo(TestCasePriority.HIGH);
        assertThat(response.getStatus()).isEqualTo(TestCaseStatus.READY);
        assertThat(response.getProjectId()).isEqualTo(2L);

        verify(testCaseRepository).findById(10L);
        verify(projectRepository).findById(2L);
        verify(testCaseRepository).save(existingTestCase);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentTestCase() {

        TestCaseRequest request = new TestCaseRequest(
                "Login atualizado",
                "Descrição atualizada",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                2L
        );

        when(testCaseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.update(999L, request))
                .isInstanceOf(TestCaseNotFoundException.class)
                .hasMessage("Caso de teste não encontrado para o ID: 999");

        verify(testCaseRepository).findById(999L);
        verify(projectRepository, never()).findById(any());
        verify(testCaseRepository, never()).save(any(TestCase.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithNonexistentProject() {

        Project currentProject = mock(Project.class);

        TestCase existingTestCase = new TestCase(
                10L,
                "Login antigo",
                "Descrição antiga",
                TestCasePriority.MEDIUM,
                TestCaseStatus.DRAFT,
                currentProject
        );

        TestCaseRequest request = new TestCaseRequest(
                "Login atualizado",
                "Descrição atualizada",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                999L
        );

        when(testCaseRepository.findById(10L))
                .thenReturn(Optional.of(existingTestCase));

        when(projectRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.update(10L, request))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Projeto não encontrado para o ID: 999");

        verify(testCaseRepository).findById(10L);
        verify(projectRepository).findById(999L);
        verify(testCaseRepository, never()).save(any(TestCase.class));
    }

    @Test
    void shouldDeleteTestCaseWhenExists() {

        Project project = mock(Project.class);

        TestCase testCase = new TestCase(
                10L,
                "Login com usuário válido",
                "Validar login com credenciais válidas",
                TestCasePriority.HIGH,
                TestCaseStatus.READY,
                project
        );

        when(testCaseRepository.findById(10L))
                .thenReturn(Optional.of(testCase));

        testCaseService.delete(10L);

        verify(testCaseRepository).findById(10L);
        verify(testCaseRepository).delete(testCase);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentTestCase() {

        when(testCaseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.delete(999L))
                .isInstanceOf(TestCaseNotFoundException.class)
                .hasMessage("Caso de teste não encontrado para o ID: 999");

        verify(testCaseRepository).findById(999L);
        verify(testCaseRepository, never()).delete(any(TestCase.class));
    }
}