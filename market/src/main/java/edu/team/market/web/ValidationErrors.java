
package edu.team.market.web;

import com.mongodb.MongoException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.http.*;
import java.util.Map;

@RestControllerAdvice
public class ValidationErrors {
    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String,String> invalid(WebExchangeBindException error) {
        var field = error.getFieldError();
        return Map.of("message", field == null ? "Check the form fields" : field.getField() + " " + field.getDefaultMessage());
    }
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String,String> changed() {
        return Map.of("message","This record changed. Refresh and try again.");
    }
}
