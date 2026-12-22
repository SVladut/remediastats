package ro.remedia;

import jakarta.validation.ConstraintViolationException;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

class ApiFailure extends RuntimeException {
    final HttpStatus status;
    final String code;
    final Map<String,Object> fields;
    ApiFailure(HttpStatus status, String code, String message) { this(status, code, message, Map.of()); }
    ApiFailure(HttpStatus status, String code, String message, Map<String,Object> fields) {
        super(message);
        this.status = status;
        this.code = code;
        this.fields = fields;
    }
    static ApiFailure invalid(String message) { return new ApiFailure(HttpStatus.BAD_REQUEST,"invalid_input",message); }
    static ApiFailure missing(String message) { return new ApiFailure(HttpStatus.NOT_FOUND,"not_found",message); }
}

@RestControllerAdvice
class ApiErrors {
    static Map<String,Object> body(String code, String message, Map<String,?> fields) {
        var data = new LinkedHashMap<String,Object>();
        data.put("code",code);
        data.put("message",message);
        if (!fields.isEmpty()) data.put("fields",fields);
        return data;
    }
    @ExceptionHandler(ApiFailure.class)
    ResponseEntity<Map<String,Object>> handle(ApiFailure error) {
        var response = ResponseEntity.status(error.status);
        if (error.fields.get("retryAfter") != null) response.header("Retry-After",error.fields.get("retryAfter").toString());
        return response.body(body(error.code,error.getMessage(),error.fields));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException error) {
        var fields = new LinkedHashMap<String,String>();
        error.getBindingResult().getFieldErrors().forEach(field -> fields.putIfAbsent(field.getField(),"Valoare obligatorie sau invalidă."));
        return ResponseEntity.badRequest().body(body("invalid_input","Verifică datele introduse.",fields));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
        ConstraintViolationException.class,MissingServletRequestParameterException.class})
    ResponseEntity<Map<String,Object>> invalid() { return handle(ApiFailure.invalid("Datele cererii nu sunt valide.")); }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Map<String,Object>> uploadLimit() {
        return handle(new ApiFailure(HttpStatus.PAYLOAD_TOO_LARGE,"image_too_large","Imaginea poate avea cel mult 5 MB."));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String,Object>> conflict() {
        return handle(new ApiFailure(HttpStatus.CONFLICT,"conflict","Datele intră în conflict cu o înregistrare existentă."));
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<Map<String,Object>> method(HttpRequestMethodNotSupportedException error) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(error.getHeaders())
            .body(body("method_not_allowed","Metodă neacceptată.",Map.of()));
    }
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Map<String,Object>> mediaType() {
        return handle(new ApiFailure(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"unsupported_media_type","Formatul cererii nu este acceptat."));
    }
}
