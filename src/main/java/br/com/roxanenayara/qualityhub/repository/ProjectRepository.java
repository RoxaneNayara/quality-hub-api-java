package br.com.roxanenayara.qualityhub.repository;

import br.com.roxanenayara.qualityhub.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}