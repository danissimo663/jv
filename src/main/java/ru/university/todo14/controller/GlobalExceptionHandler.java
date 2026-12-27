package ru.university.todo14.controller;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.university.todo14.exception.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(SocialNetworkException.class)
    public ProblemDetail handle(SocialNetworkException exception) {
        HttpStatus status = switch (exception) {
            case UserNotFoundException e -> HttpStatus.NOT_FOUND;
            case PhotoNotFoundException e -> HttpStatus.NOT_FOUND;
            case AccessDeniedException e -> HttpStatus.FORBIDDEN;
            case RelationshipException e -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ProblemDetail.forStatusAndDetail(status, exception.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ProblemDetail handleDuplicate() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Запись уже существует.");
    }
}
