package br.com.roxanenayara.qualityhub.service;
import org.springframework.transaction.annotation.Transactional;

import br.com.roxanenayara.qualityhub.dto.ProjectRequest;
import br.com.roxanenayara.qualityhub.dto.ProjectResponse;
import br.com.roxanenayara.qualityhub.exception.ProjectNotFoundException;
import br.com.roxanenayara.qualityhub.model.Project;
import br.com.roxanenayara.qualityhub.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listAll() {
        return projectRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        Project project = findEntityById(id);

        return toResponse(project);
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        Project project = new Project(
                request.name(),
                request.description(),
                request.status()
        );

        Project savedProject = projectRepository.save(project);

        return toResponse(savedProject);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = findEntityById(id);

        project.update(
                request.name(),
                request.description(),
                request.status()
        );

        Project updatedProject = projectRepository.save(project);

        return toResponse(updatedProject);
    }

    @Transactional
    public void delete(Long id) {
        Project project = findEntityById(id);

        projectRepository.delete(project);
    }

    private Project findEntityById(Long id) {
        return projectRepository
                .findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus()
        );
    }
}