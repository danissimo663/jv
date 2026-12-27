package ru.university.todo14.repository;

import ru.university.todo14.model.Photo;
import ru.university.todo14.model.User;
import ru.university.todo14.model.UserSummary;

import java.util.List;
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
    public List<UserSummary> getUsers() {
        return users.values().stream().map(u -> new UserSummary(u.getId(), u.getName())).toList();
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
    public List<Photo> getPhotos(User owner) {
        return owner.getPhotos().stream()
                .map(p -> new Photo(p.getName(), p.getLikesCount(), p.getDislikesCount()))
                .toList();
    }

    @Override
    public boolean ratePhoto(User viewer, User target, int photoNumber, boolean like) {
        if (photoNumber < 1 || photoNumber > target.getPhotos().size()) {
            return false;
        }
        target.getPhotos().get(photoNumber - 1).rate(viewer.getId(), like);
        return true;
    }
}
