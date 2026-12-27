package ru.university.todo14.api;

import ru.university.todo14.model.User;

import java.util.UUID;

public record ProfileResponse(UUID id, String name, String gender, int age, String zodiacSign) {
    public static ProfileResponse from(User user) {
        return new ProfileResponse(user.getId(), user.getName(), user.getGender(), user.getAge(), user.getZodiacSign());
    }
}
