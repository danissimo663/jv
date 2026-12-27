package ru.university.todo14.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.todo14.exception.AccessDeniedException;
import ru.university.todo14.exception.PhotoNotFoundException;
import ru.university.todo14.exception.ValidationException;
import ru.university.todo14.model.Photo;
import ru.university.todo14.model.User;
import ru.university.todo14.repository.SocialNetworkRepo;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PhotoService {
    private final ProfileService profiles;
    private final RelationService relations;
    private final SocialNetworkRepo repository;

    public PhotoService(ProfileService profiles, RelationService relations, SocialNetworkRepo repository) {
        this.profiles = profiles;
        this.relations = relations;
        this.repository = repository;
    }

    public void addPhoto(UUID ownerId, String photoName) {
        User owner = profiles.findUser(ownerId);
        if (photoName == null || photoName.isBlank())
            throw new ValidationException("Название фотографии не должно быть пустым.");
        repository.addPhoto(owner, photoName.trim());
    }

    public List<Photo> getPhotos(UUID viewerId, UUID targetId) {
        User viewer = profiles.findUser(viewerId);
        User target = profiles.findUser(targetId);
        if (!relations.canViewPhotos(viewer, target))
            throw new AccessDeniedException("Фотографии недоступны.");
        return repository.getPhotos(target);
    }

    public void checkCanRate(User viewer, User target) {
        if (viewer.getId().equals(target.getId()))
            throw new AccessDeniedException("Нельзя оценивать собственные фотографии.");
        if (relations.isBlocked(viewer, target))
            throw new AccessDeniedException("Оценка невозможна: есть блокировка.");
        if (!relations.areFriends(viewer, target))
            throw new AccessDeniedException("Оценивать фотографии могут только друзья.");
    }

    public void ratePhoto(UUID viewerId, UUID targetId, int photoNumber, boolean like) {
        User viewer = profiles.findUser(viewerId);
        User target = profiles.findUser(targetId);
        checkCanRate(viewer, target);
        if (photoNumber < 1 || !repository.ratePhoto(viewer, target, photoNumber, like))
            throw new PhotoNotFoundException("Фотографии с таким номером нет.");
    }
}
