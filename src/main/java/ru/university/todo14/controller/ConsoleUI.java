package ru.university.todo14.controller;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.university.todo14.model.User;
import ru.university.todo14.exception.SocialNetworkException;
import ru.university.todo14.service.ProfileService;
import ru.university.todo14.service.RelationService;
import ru.university.todo14.service.PhotoService;
import ru.university.todo14.model.Photo;
import ru.university.todo14.model.UserSummary;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

@Component
@Profile("console")
public class ConsoleUI implements CommandLineRunner {
    private final Scanner scanner;
    private final ProfileService profiles;
    private final RelationService relations;
    private final PhotoService photos;
    private User currentUser;

    private static final String[] ZODIAC_SIGNS = {
            "Овен", "Телец", "Близнецы", "Рак",
            "Лев", "Дева", "Весы", "Скорпион",
            "Стрелец", "Козерог", "Водолей", "Рыбы"
    };

    public ConsoleUI(ProfileService profiles, RelationService relations,
                     PhotoService photos) {
        this.profiles = java.util.Objects.requireNonNull(profiles);
        this.relations = java.util.Objects.requireNonNull(relations);
        this.photos = java.util.Objects.requireNonNull(photos);
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run(String... args) {
        boolean running = true;

        System.out.println("================================");
        System.out.println("       СОЦИАЛЬНАЯ СЕТЬ");
        System.out.println("          Вариант 13");
        System.out.println("================================");

        while (running) {
            showMenu();
            int choice = readInt("Выберите действие: ");

            try {
            switch (choice) {
                case 1:
                    createProfile();
                    break;
                case 2:
                    showUsers();
                    break;
                case 3:
                    selectUser();
                    break;
                case 4:
                    viewProfile();
                    break;
                case 5:
                    addPhoto();
                    break;
                case 6:
                    subscribe();
                    break;
                case 7:
                    ratePhoto();
                    break;
                case 8:
                    blockUser();
                    break;
                case 9:
                    unblockUser();
                    break;
                case 10:
                    showRelationships();
                    break;
                case 0:
                    running = false;
                    System.out.println("Работа программы завершена.");
                    break;
                default:
                    System.out.println("Такого пункта меню нет.");
            }
            } catch (SocialNetworkException e) {
                System.out.println(e.getMessage());
            }
        }

        scanner.close();
    }

    private void showMenu() {
        System.out.println("\n========== МЕНЮ ==========");

        if (currentUser == null) {
            System.out.println("Текущий пользователь: не выбран");
        } else {
            System.out.println("Текущий пользователь: " + currentUser.getName());
        }

        System.out.println("1. Создать профиль");
        System.out.println("2. Показать всех пользователей");
        System.out.println("3. Выбрать пользователя");
        System.out.println("4. Посмотреть профиль");
        System.out.println("5. Добавить фотографию");
        System.out.println("6. Подписаться на пользователя");
        System.out.println("7. Оценить фотографию");
        System.out.println("8. Заблокировать пользователя");
        System.out.println("9. Разблокировать пользователя");
        System.out.println("10. Посмотреть подписки и блокировки");
        System.out.println("0. Выход");
    }

    private void createProfile() {
        System.out.println("\n--- Создание профиля ---");
        String name = readText("Введите имя: ");

        System.out.println("\nВыберите пол:");
        System.out.println("1. Муж");
        System.out.println("2. Жен");

        int genderChoice;
        while (true) {
            genderChoice = readInt("Ваш выбор: ");
            if (genderChoice == 1 || genderChoice == 2) {
                break;
            }
            System.out.println("Введите 1 или 2.");
        }

        String gender = genderChoice == 1 ? "Муж" : "Жен";
        int age = readInt("Введите возраст: ");

        while (age < 1 || age > 120) {
            System.out.println("Возраст должен быть от 1 до 120.");
            age = readInt("Введите возраст ещё раз: ");
        }

        String zodiacSign = readZodiacSign();

        User created = profiles.createUser(name, gender, age, zodiacSign);

        System.out.println("\nПрофиль успешно создан.");
        System.out.println("Ваш ID: " + created.getId());

        if (currentUser == null) {
            currentUser = created;
            System.out.println("Вы вошли в созданный профиль.");
        }
    }

    private String readZodiacSign() {
        System.out.println("\nВыберите знак зодиака:");
        for (int i = 0; i < ZODIAC_SIGNS.length; i++) {
            System.out.println((i + 1) + ". " + ZODIAC_SIGNS[i]);
        }

        while (true) {
            int choice = readInt("Ваш выбор: ");
            if (choice >= 1 && choice <= ZODIAC_SIGNS.length) {
                return ZODIAC_SIGNS[choice - 1];
            }
            System.out.println("Введите число от 1 до 12.");
        }
    }

    private void showUsers() {
        System.out.println("\n--- Список пользователей ---");
        List<UserSummary> users = profiles.getUsers();
        if (users.isEmpty()) {
            System.out.println("Пользователей пока нет.");
            return;
        }

        for (UserSummary user : users) {
            System.out.println("ID: " + user.getId() + " | Имя: " + user.getName());
        }
    }

    private void selectUser() {
        if (profiles.getUsers().isEmpty()) {
            System.out.println("Сначала создайте профиль.");
            return;
        }

        showUsers();
        UUID id = readUUID("Введите ID пользователя: ");
        User user = profiles.findUser(id);

        currentUser = user;
        System.out.println("Вы вошли в профиль: " + user.getName());
    }

    private void viewProfile() {
        if (!checkCurrentUser()) {
            return;
        }

        showUsers();
        UUID id = readUUID("Введите ID профиля для просмотра: ");
        User target = profiles.findUser(id);

        showProfile(profiles.findUser(currentUser.getId()), target);
    }

    private void addPhoto() {
        if (!checkCurrentUser()) {
            return;
        }

        String photoName = readText("Введите название фотографии: ");
        photos.addPhoto(currentUser.getId(), photoName);
        System.out.println("Фотография добавлена.");
    }

    private void subscribe() {
        if (!checkCurrentUser()) {
            return;
        }

        showUsers();
        UUID id = readUUID("Введите ID пользователя: ");
        boolean friends = relations.subscribe(currentUser.getId(), id);
        System.out.println("Вы успешно подписались на пользователя.");
        if (friends) System.out.println("Теперь вы друзья!");
    }

    private void ratePhoto() {
        if (!checkCurrentUser()) {
            return;
        }

        showUsers();
        UUID id = readUUID("Введите ID владельца фотографии: ");
        User target = profiles.findUser(id);

        photos.checkCanRate(profiles.findUser(currentUser.getId()), target);
        List<Photo> available = photos.getPhotos(currentUser.getId(), target.getId());
        if (available.isEmpty()) {
            System.out.println("У пользователя пока нет фотографий.");
            return;
        }
        System.out.println("\nФотографии пользователя:");
        for (int i = 0; i < available.size(); i++) {
            System.out.println((i + 1) + ". " + available.get(i).getName());
        }

        int photoNumber = readInt("Введите номер фотографии: ");
        System.out.println("1. Лайк");
        System.out.println("2. Дизлайк");
        int rating = readInt("Выберите оценку: ");

        if (rating != 1 && rating != 2) {
            System.out.println("Неверный вариант оценки.");
            return;
        }

        photos.ratePhoto(currentUser.getId(), target.getId(), photoNumber, rating == 1);
        System.out.println(rating == 1 ? "Вы поставили лайк." : "Вы поставили дизлайк.");
    }

    private void blockUser() {
        if (!checkCurrentUser()) {
            return;
        }

        showUsers();
        UUID id = readUUID("Введите ID пользователя для блокировки: ");
        relations.block(currentUser.getId(), id);
        System.out.println("Пользователь заблокирован.");
    }

    private void unblockUser() {
        if (!checkCurrentUser()) {
            return;
        }

        showUsers();
        UUID id = readUUID("Введите ID пользователя для разблокировки: ");
        relations.unblock(currentUser.getId(), id);
        System.out.println("Блокировка снята.");
    }

    private void showRelationships() {
        if (!checkCurrentUser()) {
            return;
        }

        currentUser = profiles.findUser(currentUser.getId());
        System.out.println("\n--- Подписки ---");
        if (currentUser.getSubscriptions().isEmpty()) {
            System.out.println("Подписок нет.");
        } else {
            for (UUID id : currentUser.getSubscriptions()) {
                User user = profiles.findUser(id);
                if (user != null) {
                    System.out.println(user.getName());
                }
            }
        }

        System.out.println("\n--- Заблокированные пользователи ---");
        if (currentUser.getBlockedUsers().isEmpty()) {
            System.out.println("Заблокированных пользователей нет.");
        } else {
            for (UUID id : currentUser.getBlockedUsers()) {
                User user = profiles.findUser(id);
                if (user != null) {
                    System.out.println(user.getName());
                }
            }
        }
    }

    private void showProfile(User viewer, User target) {
        System.out.println("\n--- Профиль пользователя ---");
        System.out.println("Имя: " + target.getName());
        if (!relations.canViewDetails(viewer, target)) {
            System.out.println("Остальная информация недоступна.");
            return;
        }
        System.out.println("Пол: " + target.getGender());
        System.out.println("Возраст: " + target.getAge());
        System.out.println("Знак зодиака: " + target.getZodiacSign());
        if (!relations.canViewPhotos(viewer, target)) {
            System.out.println("Фотографии доступны только подписчикам.");
            return;
        }
        List<Photo> available = photos.getPhotos(viewer.getId(), target.getId());
        if (available.isEmpty()) System.out.println("Фотографий пока нет.");
        for (int i = 0; i < available.size(); i++) {
            Photo photo = available.get(i);
            System.out.println((i + 1) + ". " + photo.getName()
                + " | Лайки: " + photo.getLikesCount()
                + " | Дизлайки: " + photo.getDislikesCount());
        }
    }

    private UUID readUUID(String message) {
        while (true) {
            try {
                return UUID.fromString(readText(message));
            } catch (IllegalArgumentException e) {
                System.out.println("Введите корректный UUID пользователя.");
            }
        }
    }

    private boolean checkCurrentUser() {
        if (currentUser == null) {
            System.out.println("Сначала создайте профиль или выберите пользователя.");
            return false;
        }
        return true;
    }

    private String readText(String message) {
        while (true) {
            System.out.print(message);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Поле не должно быть пустым.");
        }
    }

    private int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }
}
