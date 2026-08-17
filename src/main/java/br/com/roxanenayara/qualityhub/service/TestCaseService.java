package br.com.roxanenayara.qualityhub.service;

import br.com.roxanenayara.qualityhub.repository.ProjectRepository;
import br.com.roxanenayara.qualityhub.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import br.com.roxanenayara.qualityhub.dto.TestCaseRequest;
import br.com.roxanenayara.qualityhub.dto.TestCaseResponse;
import br.com.roxanenayara.qualityhub.exception.ProjectNotFoundException;
import br.com.roxanenayara.qualityhub.model.Project;
import br.com.roxanenayara.qualityhub.model.TestCase;
import br.com.roxanenayara.qualityhub.exception.TestCaseNotFoundException;

import java.util.List;

@Service
public class TestCaseService {

    private final TestCaseRepository testCaseRepository;
    private final ProjectRepository projectRepository;

    public TestCaseService(
            TestCaseRepository testCaseRepository,
            ProjectRepository projectRepository
    ) {
        this.testCaseRepository = testCaseRepository;
        this.projectRepository = projectRepository;
    }

    public TestCaseResponse create(TestCaseRequest request) {

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException(request.getProjectId()));

        TestCase testCase = new TestCase(
                null,
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                project
        );

        TestCase savedTestCase = testCaseRepository.save(testCase);

        return new TestCaseResponse(
                savedTestCase.getId(),
                savedTestCase.getTitle(),
                savedTestCase.getDescription(),
                savedTestCase.getPriority(),
                savedTestCase.getStatus(),
                savedTestCase.getProject().getId()
        );
    }

    public TestCaseResponse findById(Long id) {

        TestCase testCase = testCaseRepository.findById(id)
                .orElseThrow(() -> new TestCaseNotFoundException(id));

        return new TestCaseResponse(
                testCase.getId(),
                testCase.getTitle(),
                testCase.getDescription(),
                testCase.getPriority(),
                testCase.getStatus(),
                testCase.getProject().getId()
        );
    }

    public List<TestCaseResponse> listAll() {
        return testCaseRepository.findAll()
                .stream()
                .map(testCase -> new TestCaseResponse(
                        testCase.getId(),
                        testCase.getTitle(),
                        testCase.getDescription(),
                        testCase.getPriority(),
                        testCase.getStatus(),
                        testCase.getProject().getId()
                ))
                .toList();
    }

    public TestCaseResponse update(Long id, TestCaseRequest request) {

        TestCase testCase = testCaseRepository.findById(id)
                .orElseThrow(() -> new TestCaseNotFoundException(id));

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException(request.getProjectId()));

        testCase.setTitle(request.getTitle());
        testCase.setDescription(request.getDescription());
        testCase.setPriority(request.getPriority());
        testCase.setStatus(request.getStatus());
        testCase.setProject(project);

        TestCase updatedTestCase = testCaseRepository.save(testCase);

        return new TestCaseResponse(
                updatedTestCase.getId(),
                updatedTestCase.getTitle(),
                updatedTestCase.getDescription(),
                updatedTestCase.getPriority(),
                updatedTestCase.getStatus(),
                updatedTestCase.getProject().getId()
        );
    }

    public void delete(Long id) {

        TestCase testCase = testCaseRepository.findById(id)
                .orElseThrow(() -> new TestCaseNotFoundException(id));

        testCaseRepository.delete(testCase);
    }

}