package ru.university.todo14.exception;

public class AccessDeniedException extends SocialNetworkException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
