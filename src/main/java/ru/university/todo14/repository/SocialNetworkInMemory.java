package ru.university.todo14.repository;

import ru.university.todo14.model.User;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class SocialNetworkInMemory implements SocialNetworkRepo {
    private final Map<UUID, User> users;

    public SocialNetworkInMemory(Map<UUID, User> users) {
        this.users = Objects.requireNonNull(users);
    }

    @Override
    public User createUser(User user) {
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public ArrayList<User> getUsers() {
        return new ArrayList<>(users.values());
    }

    @Override
    public User findUser(UUID id) {
        return users.get(id);
    }
}
