package ru.university.todo14.model;

import ru.university.todo14.repository.PhotoRepoInMemory;

import java.util.ArrayList;
import java.util.UUID;

public class User {
    private UUID id;
    private String name;
    private String gender;
    private int age;
    private String zodiacSign;

    private ArrayList<PhotoRepoInMemory> photos;
    private ArrayList<UUID> subscriptions;
    private ArrayList<UUID> blockedUsers;

    public User(UUID id, String name, String gender,
                int age, String zodiacSign) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.zodiacSign = zodiacSign;

        photos = new ArrayList<>();
        subscriptions = new ArrayList<>();
        blockedUsers = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public String getZodiacSign() {
        return zodiacSign;
    }

    public ArrayList<PhotoRepoInMemory> getPhotos() {
        return photos;
    }

    public ArrayList<UUID> getSubscriptions() {
        return subscriptions;
    }

    public ArrayList<UUID> getBlockedUsers() {
        return blockedUsers;
    }

    public void addPhoto(String photoName) {
        photos.add(new PhotoRepoInMemory(photoName));
    }
}
