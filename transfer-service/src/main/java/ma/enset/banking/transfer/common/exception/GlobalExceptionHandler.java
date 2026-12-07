package ma.enset.banking.transfer.common.exception;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> onBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> onNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({CommandExecutionException.class, QueryExecutionException.class, CompletionException.class})
    public ResponseEntity<Map<String, String>> onAxonError(RuntimeException ex) {
        Throwable root = ex.getCause();
        while (root != null && root.getCause() != null
                && !(root instanceof IllegalArgumentException)
                && !(root instanceof NoSuchElementException)) {
            root = root.getCause();
        }
        String raw = (root != null && root.getMessage() != null) ? root.getMessage() : ex.getMessage();
        String msg = raw == null ? "Erreur interne" : raw.replaceFirst("^An exception was thrown by the remote message handling component:\\s*", "");
        HttpStatus status = (root instanceof NoSuchElementException || msg.toLowerCase().contains("introuvable"))
                ? HttpStatus.NOT_FOUND
                : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(Map.of("error", msg));
    }
}
