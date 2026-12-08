package br.agendafacil.exception;

import br.agendafacil.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * Converte todas as exceções no formato único de erro do contrato, sem stack trace.
 *
 * <ul>
 *   <li>{@link BusinessException} → status e código da própria exceção (400, 404, 409)</li>
 *   <li>Falha de validação / JSON inválido → 400 DADOS_INVALIDOS (RN01)</li>
 *   <li>{@link DataAccessException} → 503 SERVICO_INDISPONIVEL</li>
 *   <li>Qualquer outra exceção → 500 ERRO_INTERNO</li>
 * </ul>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    static final String DADOS_INVALIDOS = "DADOS_INVALIDOS";
    static final String SERVICO_INDISPONIVEL = "SERVICO_INDISPONIVEL";
    static final String ERRO_INTERNO = "ERRO_INTERNO";

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        return build(ex.getStatus(), ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(" "));
        if (message.isBlank()) {
            message = "Dados da requisição inválidos.";
        }
        return build(HttpStatus.BAD_REQUEST, DADOS_INVALIDOS, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, DADOS_INVALIDOS,
                "Corpo da requisição inválido ou com formato incorreto (datas no formato yyyy-MM-ddTHH:mm:ss).");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, DADOS_INVALIDOS,
                "Valor inválido para o parâmetro '" + ex.getName() + "'.");
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException ex) {
        log.error("Falha de acesso ao banco de dados: {}", ex.getMessage());
        return build(HttpStatus.SERVICE_UNAVAILABLE, SERVICO_INDISPONIVEL,
                "Serviço temporariamente indisponível. Tente novamente mais tarde.");
    }

    // Erros do próprio Spring MVC: mantêm o status HTTP correto, mas no formato padrão.
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO", "Rota não encontrada.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NAO_PERMITIDO",
                "Método " + ex.getMethod() + " não suportado nesta rota.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, DADOS_INVALIDOS,
                "Content-Type não suportado. Use application/json.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Erro inesperado", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ERRO_INTERNO,
                "Ocorreu um erro interno inesperado.");
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.of(code, message));
    }
}
