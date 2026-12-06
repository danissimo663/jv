package ru.university.todo14;

import ru.university.todo14.controller.ConsoleUI;
import ru.university.todo14.model.User;
import ru.university.todo14.repository.SocialNetworkRepo;
import ru.university.todo14.repository.SocialNetworkInMemory;
import ru.university.todo14.service.ProfileService;
import ru.university.todo14.service.RelationService;
import ru.university.todo14.service.PhotoService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        Map<UUID, User> userMap = new LinkedHashMap<>();
        SocialNetworkRepo userRepo = new SocialNetworkInMemory(userMap);

        ProfileService profileService = new ProfileService(userRepo);
        RelationService relationService = new RelationService(profileService);
        PhotoService photoService = new PhotoService(profileService, relationService);

        Scanner scanner = new Scanner(System.in);
        ConsoleUI controller = new ConsoleUI(profileService, relationService, photoService, scanner);
        controller.start();
    }
}
