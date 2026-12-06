package ru.university.todo14.repository;

import ru.university.todo14.model.User;
import java.util.ArrayList;
import java.util.UUID;

public interface SocialNetworkRepo {
    User createUser(User user);
    ArrayList<User> getUsers();
    User findUser(UUID id);
}
