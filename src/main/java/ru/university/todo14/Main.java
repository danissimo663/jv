package ru.university.todo14;

import ru.university.todo14.controller.ConsoleUI;
import ru.university.todo14.repository.SocialNetworkRepo;
import ru.university.todo14.repository.SocialNetworkH2;
import ru.university.todo14.service.ProfileService;
import ru.university.todo14.service.RelationService;
import ru.university.todo14.service.PhotoService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        SocialNetworkRepo userRepo = new SocialNetworkH2();

        ProfileService profileService = new ProfileService(userRepo);
        RelationService relationService = new RelationService(profileService);
        PhotoService photoService = new PhotoService(profileService, relationService);

        Scanner scanner = new Scanner(System.in);
        ConsoleUI controller = new ConsoleUI(profileService, relationService, photoService, scanner);
        controller.start();
    }
}
