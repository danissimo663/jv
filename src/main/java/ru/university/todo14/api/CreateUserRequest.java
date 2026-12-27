package ru.university.todo14.api;

public record CreateUserRequest(String name, String gender, int age, String zodiacSign) {
}
