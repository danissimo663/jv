package ru.university.todo14.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.todo14.api.RelationsResponse;
import ru.university.todo14.model.User;
import ru.university.todo14.service.ProfileService;
import ru.university.todo14.service.RelationService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/me")
public class RelationController {
    private final ProfileService profiles;
    private final RelationService relations;

    public RelationController(ProfileService profiles, RelationService relations) {
        this.profiles = profiles;
        this.relations = relations;
    }

    @GetMapping("/relations")
    public RelationsResponse getRelations(@RequestHeader("X-User-Id") UUID viewer) {
        User user = profiles.findUser(viewer);
        return new RelationsResponse(user.getSubscriptions(), user.getBlockedUsers());
    }

    @PostMapping("/subscriptions/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Boolean> subscribe(@RequestHeader("X-User-Id") UUID viewer, @PathVariable("id") UUID id) {
        return Map.of("friends", relations.subscribe(viewer, id));
    }

    @PostMapping("/blocks/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public void block(@RequestHeader("X-User-Id") UUID viewer, @PathVariable("id") UUID id) {
        relations.block(viewer, id);
    }

    @DeleteMapping("/blocks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblock(@RequestHeader("X-User-Id") UUID viewer, @PathVariable("id") UUID id) {
        relations.unblock(viewer, id);
    }
}
