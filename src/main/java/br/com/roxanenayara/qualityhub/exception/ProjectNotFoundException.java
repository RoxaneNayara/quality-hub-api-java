package br.com.roxanenayara.qualityhub.exception;

public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(Long id) {
        super("Projeto não encontrado para o ID: " + id);
    }
}