package ru.university.todo14.api;

import java.util.List;
import java.util.UUID;

public final class RelationsResponse {
    private final List<UUID> subscriptions;
    private final List<UUID> blockedUsers;

    public RelationsResponse(List<UUID> subscriptions, List<UUID> blockedUsers) {
        this.subscriptions = subscriptions;
        this.blockedUsers = blockedUsers;
    }

    public List<UUID> getSubscriptions() {
        return subscriptions;
    }

    public List<UUID> getBlockedUsers() {
        return blockedUsers;
    }
}
