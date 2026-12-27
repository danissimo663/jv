package ru.university.todo14.model;

import java.util.UUID;

public final class UserSummary {
    private final UUID id;
    private final String name;

    public UserSummary(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
