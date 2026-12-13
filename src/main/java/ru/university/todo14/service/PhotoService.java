package ru.university.todo14.service;

import ru.university.todo14.exception.*;
import ru.university.todo14.model.User;
import ru.university.todo14.repository.PhotoRepoInMemory;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PhotoService {
    private final ProfileService profiles;
    private final RelationService relations;

    public PhotoService(ProfileService profiles, RelationService relations) {
        this.profiles = Objects.requireNonNull(profiles);
        this.relations = Objects.requireNonNull(relations);
    }

    public void addPhoto(User owner, String photoName) {
        owner = profiles.requireUser(owner);
        if (photoName == null || photoName.trim().isEmpty())
            throw new ValidationException("Название фотографии не должно быть пустым.");
        profiles.getRepository().addPhoto(owner, photoName.trim());
    }

    public List<PhotoRepoInMemory> getPhotos(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        if (!relations.canViewPhotos(viewer, target))
            throw new AccessDeniedException("Фотографии недоступны.");
        return new ArrayList<>(target.getPhotos());
    }

    public void checkCanRate(User viewer, User target) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        if (viewer.getId().equals(target.getId()))
            throw new AccessDeniedException("Нельзя оценивать собственные фотографии.");
        if (relations.isBlocked(viewer, target))
            throw new AccessDeniedException("Оценка невозможна: есть блокировка.");
        if (!relations.areFriends(viewer, target))
            throw new AccessDeniedException("Оценивать фотографии могут только друзья.");
    }

    public void ratePhoto(User viewer, User target, int photoNumber, boolean like) {
        viewer = profiles.requireUser(viewer);
        target = profiles.requireUser(target);
        checkCanRate(viewer, target);
        if (photoNumber < 1 || photoNumber > target.getPhotos().size())
            throw new PhotoNotFoundException("Фотографии с таким номером нет.");
        profiles.getRepository().ratePhoto(viewer, target, photoNumber, like);
    }
}
