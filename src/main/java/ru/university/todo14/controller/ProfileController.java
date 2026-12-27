package ru.university.todo14.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.todo14.api.CreateUserRequest;
import ru.university.todo14.api.ProfileResponse;
import ru.university.todo14.model.UserSummary;
import ru.university.todo14.service.ProfileService;
import ru.university.todo14.service.RelationService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class ProfileController {
    private final ProfileService profiles;
    private final RelationService relations;

    public ProfileController(ProfileService profiles, RelationService relations) {
        this.profiles = profiles;
        this.relations = relations;
    }

    @GetMapping
    public List<UserSummary> getUsers() {
        return profiles.getUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse create(@RequestBody CreateUserRequest request) {
        return ProfileResponse.from(profiles.createUser(
                request.getName(), request.getGender(), request.getAge(), request.getZodiacSign()));
    }

    @GetMapping("/{id}")
    public ProfileResponse getProfile(@RequestHeader("X-User-Id") UUID viewer, @PathVariable("id") UUID id) {
        return ProfileResponse.from(relations.viewProfile(viewer, id));
    }
}
