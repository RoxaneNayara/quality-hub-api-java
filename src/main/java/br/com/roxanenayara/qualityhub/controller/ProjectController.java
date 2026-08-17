package br.com.roxanenayara.qualityhub.controller;

import br.com.roxanenayara.qualityhub.dto.ProjectResponse;
import br.com.roxanenayara.qualityhub.service.ProjectService;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.roxanenayara.qualityhub.dto.ProjectRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Validated
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping({"", "/"})
    public List<ProjectResponse> listAll() {
        return projectService.listAll();
    }

    @GetMapping("/{id}")
    public ProjectResponse findById(
            @PathVariable
            @Positive(message = "O ID do projeto deve ser maior que zero.")
            Long id
    ) {
        return projectService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(
            @Valid @RequestBody ProjectRequest request
    ) {
        ProjectResponse project = projectService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(project);
    }

    @PutMapping("/{id}")
    public ProjectResponse update(
            @PathVariable
            @Positive(message = "O ID do projeto deve ser maior que zero.")
            Long id,

            @Valid
            @RequestBody
            ProjectRequest request
    ) {
        return projectService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable
            @Positive(message = "O ID do projeto deve ser maior que zero.")
            Long id
    ) {
        projectService.delete(id);

        return ResponseEntity
                .noContent()
                .build();
    }

}
