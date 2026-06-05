package orbita.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import orbita.api.dto.Dto.ErroDTO;
import orbita.dao.DaoException;
import orbita.servico.RegraNegocioException;

/** Converte exceções de domínio/infra em respostas JSON consistentes. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroDTO> regra(RegraNegocioException e) {
        return ResponseEntity.badRequest().body(new ErroDTO(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroDTO> validacao(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .orElse("Dados inválidos.");
        return ResponseEntity.badRequest().body(new ErroDTO(msg));
    }

    @ExceptionHandler(DaoException.class)
    public ResponseEntity<ErroDTO> dados(DaoException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErroDTO("Falha ao acessar os dados. Tente novamente."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroDTO> geral(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroDTO("Erro inesperado: " + e.getMessage()));
    }
}
