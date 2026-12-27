package ru.university.todo14.repository;

import ru.university.todo14.model.Photo;
import ru.university.todo14.model.User;
import ru.university.todo14.model.UserSummary;

import java.util.List;
import java.util.UUID;

public interface SocialNetworkRepo {
    User createUser(User user);
    List<UserSummary> getUsers();
    User findUser(UUID id);
    void subscribe(User viewer, User target);
    void block(User viewer, User target);
    boolean unblock(User viewer, User target);
    void addPhoto(User owner, String name);
    List<Photo> getPhotos(User owner);
    boolean ratePhoto(User viewer, User target, int photoNumber, boolean like);
}
