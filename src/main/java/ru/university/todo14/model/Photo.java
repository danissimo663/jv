package ru.university.todo14.model;

public final class Photo {
    private final String name;
    private final int likesCount;
    private final int dislikesCount;

    public Photo(String name, int likesCount, int dislikesCount) {
        this.name = name;
        this.likesCount = likesCount;
        this.dislikesCount = dislikesCount;
    }

    public String getName() {
        return name;
    }

    public int getLikesCount() {
        return likesCount;
    }

    public int getDislikesCount() {
        return dislikesCount;
    }
}
