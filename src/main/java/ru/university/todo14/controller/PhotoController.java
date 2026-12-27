package ru.university.todo14.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.todo14.api.AddPhotoRequest;
import ru.university.todo14.api.RatePhotoRequest;
import ru.university.todo14.exception.ValidationException;
import ru.university.todo14.model.Photo;
import ru.university.todo14.service.PhotoService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PhotoController {
    private final PhotoService photos;

    public PhotoController(PhotoService photos) {
        this.photos = photos;
    }

    @PostMapping("/me/photos")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@RequestHeader("X-User-Id") UUID viewer, @RequestBody AddPhotoRequest request) {
        photos.addPhoto(viewer, request.getName());
    }

    @GetMapping("/users/{id}/photos")
    public List<Photo> getPhotos(@RequestHeader("X-User-Id") UUID viewer, @PathVariable("id") UUID id) {
        return photos.getPhotos(viewer, id);
    }

    @PutMapping("/users/{id}/photos/{number}/rating")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rate(@RequestHeader("X-User-Id") UUID viewer, @PathVariable("id") UUID id,
                     @PathVariable("number") int number, @RequestBody RatePhotoRequest request) {
        if (request.getLike() == null) {
            throw new ValidationException("Укажите оценку в поле like.");
        }
        photos.ratePhoto(viewer, id, number, request.getLike());
    }
}
