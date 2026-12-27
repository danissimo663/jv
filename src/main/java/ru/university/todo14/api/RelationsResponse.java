package ru.university.todo14.api;

import java.util.List;
import java.util.UUID;

public record RelationsResponse(List<UUID> subscriptions, List<UUID> blockedUsers) {
}
