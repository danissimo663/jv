package ru.university.todo14.api;

import ru.university.todo14.model.User;

import java.util.UUID;

public final class ProfileResponse {
    private final UUID id;
    private final String name;
    private final String gender;
    private final int age;
    private final String zodiacSign;

    public ProfileResponse(UUID id, String name, String gender, int age, String zodiacSign) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.zodiacSign = zodiacSign;
    }

    public static ProfileResponse from(User user) {
        return new ProfileResponse(user.getId(), user.getName(), user.getGender(), user.getAge(), user.getZodiacSign());
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public String getZodiacSign() {
        return zodiacSign;
    }
}
