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

    @Override
    public void subscribe(User viewer, User target) {
        viewer.getSubscriptions().add(target.getId());
    }

    @Override
    public void block(User viewer, User target) {
        viewer.getBlockedUsers().add(target.getId());
    }

    @Override
    public boolean unblock(User viewer, User target) {
        return viewer.getBlockedUsers().remove(target.getId());
    }

    @Override
    public void addPhoto(User owner, String name) {
        owner.addPhoto(name);
    }

    @Override
    public void ratePhoto(User viewer, User target, int photoNumber, boolean like) {
        target.getPhotos().get(photoNumber - 1).rate(viewer.getId(), like);
    }
}
