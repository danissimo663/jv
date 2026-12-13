package ru.university.todo14.exception;

public class UserNotFoundException extends SocialNetworkException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
