package ru.university.todo14.repository;

import java.util.UUID;

public interface PhotoRepo {

    String getName();

    int getLikesCount();

    int getDislikesCount();

    void rate(UUID userId, boolean like);
}
