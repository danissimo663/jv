package ru.university.todo14.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.todo14.exception.AccessDeniedException;
import ru.university.todo14.exception.RelationshipException;
import ru.university.todo14.model.User;
import ru.university.todo14.repository.SocialNetworkRepo;

import java.util.UUID;

@Service
@Transactional
public class RelationService {
    private final ProfileService profiles;
    private final SocialNetworkRepo repository;

    public RelationService(ProfileService profiles, SocialNetworkRepo repository) {
        this.profiles = profiles;
        this.repository = repository;
    }

    boolean isBlocked(User first, User second) {
        return first.getBlockedUsers().contains(second.getId())
            || second.getBlockedUsers().contains(first.getId());
    }

    boolean areFriends(User first, User second) {
        return !isBlocked(first, second)
            && first.getSubscriptions().contains(second.getId())
            && second.getSubscriptions().contains(first.getId());
    }

    public boolean canViewDetails(User viewer, User target) {
        return viewer.getId().equals(target.getId()) || !isBlocked(viewer, target);
    }

    public boolean canViewPhotos(User viewer, User target) {
        return viewer.getId().equals(target.getId()) ||
            (!isBlocked(viewer, target) && viewer.getSubscriptions().contains(target.getId()));
    }

    public User viewProfile(UUID viewerId, UUID targetId) {
        User viewer = profiles.findUser(viewerId);
        User target = profiles.findUser(targetId);
        if (!canViewDetails(viewer, target))
            throw new AccessDeniedException("Информация профиля недоступна.");
        return target;
    }

    // Возвращает true, если после подписки пользователи стали друзьями.
    public boolean subscribe(UUID viewerId, UUID targetId) {
        User viewer = profiles.findUser(viewerId);
        User target = profiles.findUser(targetId);
        if (viewerId.equals(targetId))
            throw new RelationshipException("Нельзя подписаться на самого себя.");
        if (isBlocked(viewer, target))
            throw new AccessDeniedException("Подписка невозможна: есть блокировка.");
        if (viewer.getSubscriptions().contains(targetId))
            throw new RelationshipException("Вы уже подписаны на этого пользователя.");
        repository.subscribe(viewer, target);
        return target.getSubscriptions().contains(viewerId);
    }

    public void block(UUID viewerId, UUID targetId) {
        User viewer = profiles.findUser(viewerId);
        User target = profiles.findUser(targetId);
        if (viewerId.equals(targetId))
            throw new RelationshipException("Нельзя заблокировать самого себя.");
        if (viewer.getBlockedUsers().contains(targetId))
            throw new RelationshipException("Этот пользователь уже заблокирован.");
        repository.block(viewer, target);
    }

    public void unblock(UUID viewerId, UUID targetId) {
        User viewer = profiles.findUser(viewerId);
        User target = profiles.findUser(targetId);
        if (!repository.unblock(viewer, target))
            throw new RelationshipException("Этот пользователь не заблокирован вами.");
    }
}
