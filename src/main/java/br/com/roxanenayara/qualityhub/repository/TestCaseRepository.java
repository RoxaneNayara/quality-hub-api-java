package br.com.roxanenayara.qualityhub.repository;

import br.com.roxanenayara.qualityhub.model.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
}