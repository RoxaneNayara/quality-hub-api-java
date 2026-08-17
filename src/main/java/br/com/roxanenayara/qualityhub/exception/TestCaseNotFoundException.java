package br.com.roxanenayara.qualityhub.exception;

public class TestCaseNotFoundException extends RuntimeException {

    public TestCaseNotFoundException(Long id) {
        super("Caso de teste não encontrado para o ID: " + id);
    }
}