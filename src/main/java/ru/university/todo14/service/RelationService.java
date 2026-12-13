package ru.university.todo14.service;

import ru.university.todo14.exception.*;
import ru.university.todo14.model.User;
import java.util.Objects;

public class RelationService {
    private final ProfileService profiles;

    public RelationService(ProfileService profiles) {
        this.profiles = Objects.requireNonNull(profiles);
    }

    public boolean isBlocked(User first, User second) {
        first = profiles.requireUser(first);
        second = profiles.requireUser(second);
        return first.getBlockedUsers().contains(second.getId())
            || second.getBlockedUsers().contains(first.getId());
    }

    public boolean areFriends(User first, User second) {
        first = profiles.requireUser(first);
        second = profiles.requireUser(second);
        return !isBlocked(first, second)
            && first.getSubscriptions().contains(second.getId())
            && second.getSubscriptions().contains(first.getId());
    }

    public boolean canViewDetails(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        return viewer.getId().equals(target.getId()) || !isBlocked(viewer, target);
    }

    public boolean canViewPhotos(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        return viewer.getId().equals(target.getId()) ||
            (!isBlocked(viewer, target) && viewer.getSubscriptions().contains(target.getId()));
    }

    // Возвращает true, если после подписки пользователи стали друзьями.
    public boolean subscribe(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        if (viewer.getId().equals(target.getId()))
            throw new RelationshipException("Нельзя подписаться на самого себя.");
        if (isBlocked(viewer, target))
            throw new AccessDeniedException("Подписка невозможна: есть блокировка.");
        if (viewer.getSubscriptions().contains(target.getId()))
            throw new RelationshipException("Вы уже подписаны на этого пользователя.");
        profiles.getRepository().subscribe(viewer, target);
        return areFriends(viewer, target);
    }

    public void block(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        if (viewer.getId().equals(target.getId()))
            throw new RelationshipException("Нельзя заблокировать самого себя.");
        if (viewer.getBlockedUsers().contains(target.getId()))
            throw new RelationshipException("Этот пользователь уже заблокирован.");
        profiles.getRepository().block(viewer, target);
    }

    public void unblock(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        if (!profiles.getRepository().unblock(viewer, target))
            throw new RelationshipException("Этот пользователь не заблокирован вами.");
    }
}
