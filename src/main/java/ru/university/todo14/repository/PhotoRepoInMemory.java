package ru.university.todo14.repository;

import java.util.ArrayList;
import java.util.UUID;

public class PhotoRepoInMemory implements PhotoRepo {
    private String name;
    private ArrayList<UUID> likes;
    private ArrayList<UUID> dislikes;

    public PhotoRepoInMemory(String name) {
        this.name = name;
        likes = new ArrayList<>();
        dislikes = new ArrayList<>();
    }
    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getLikesCount() {
        return likes.size();
    }

    @Override
    public int getDislikesCount() {
        return dislikes.size();
    }

    @Override
    public void rate(UUID userId, boolean like) {
        likes.remove(userId);
        dislikes.remove(userId);

        if (like) {
            likes.add(userId);
        } else {
            dislikes.add(userId);
        }
    }
}
