package br.com.roxanenayara.qualityhub.dto;

import br.com.roxanenayara.qualityhub.model.TestCasePriority;
import br.com.roxanenayara.qualityhub.model.TestCaseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TestCaseRequest {

    @NotBlank(message = "O título do caso de teste é obrigatório.")
    @Size(max = 150, message = "O título do caso de teste deve ter no máximo 150 caracteres.")
    private String title;

    @NotBlank(message = "A descrição do caso de teste é obrigatória.")
    private String description;

    @NotNull(message = "A prioridade do caso de teste é obrigatória.")
    private TestCasePriority priority;

    @NotNull(message = "O status do caso de teste é obrigatório.")
    private TestCaseStatus status;

    @NotNull(message = "O projeto é obrigatório.")
    private Long projectId;

    public TestCaseRequest() {
    }

    public TestCaseRequest(
            String title,
            String description,
            TestCasePriority priority,
            TestCaseStatus status,
            Long projectId
    ) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TestCasePriority getPriority() {
        return priority;
    }

    public void setPriority(TestCasePriority priority) {
        this.priority = priority;
    }

    public TestCaseStatus getStatus() {
        return status;
    }

    public void setStatus(TestCaseStatus status) {
        this.status = status;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
}