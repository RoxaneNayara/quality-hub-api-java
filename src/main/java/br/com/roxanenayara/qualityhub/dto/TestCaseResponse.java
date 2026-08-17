package br.com.roxanenayara.qualityhub.dto;

import br.com.roxanenayara.qualityhub.model.TestCasePriority;
import br.com.roxanenayara.qualityhub.model.TestCaseStatus;

public class TestCaseResponse {

    private Long id;
    private String title;
    private String description;
    private TestCasePriority priority;
    private TestCaseStatus status;
    private Long projectId;

    public TestCaseResponse() {
    }

    public TestCaseResponse(
            Long id,
            String title,
            String description,
            TestCasePriority priority,
            TestCaseStatus status,
            Long projectId
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.projectId = projectId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TestCasePriority getPriority() {
        return priority;
    }

    public TestCaseStatus getStatus() {
        return status;
    }

    public Long getProjectId() {
        return projectId;
    }
}