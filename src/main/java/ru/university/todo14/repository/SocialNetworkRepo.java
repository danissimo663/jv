package ru.university.todo14.repository;

import ru.university.todo14.model.User;
import java.util.ArrayList;
import java.util.UUID;

public interface SocialNetworkRepo {
    User createUser(User user);
    ArrayList<User> getUsers();
    User findUser(UUID id);
    void subscribe(User viewer, User target);
    void block(User viewer, User target);
    boolean unblock(User viewer, User target);
    void addPhoto(User owner, String name);
    void ratePhoto(User viewer, User target, int photoNumber, boolean like);
}
