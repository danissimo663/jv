package ru.university.todo14.service;

import ru.university.todo14.exception.*;
import ru.university.todo14.model.User;
import ru.university.todo14.repository.SocialNetworkRepo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

public class ProfileService {
    private final SocialNetworkRepo repository;
    private static final String[] ZODIAC_SIGNS = {
        "Овен", "Телец", "Близнецы", "Рак", "Лев", "Дева",
        "Весы", "Скорпион", "Стрелец", "Козерог", "Водолей", "Рыбы"
    };

    public ProfileService(SocialNetworkRepo repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    SocialNetworkRepo getRepository() {
        return repository;
    }

    public User createUser(String name, String gender, int age, String zodiacSign) {
        if (name == null || name.trim().isEmpty())
            throw new ValidationException("Имя не должно быть пустым.");
        if (!"Муж".equals(gender) && !"Жен".equals(gender))
            throw new ValidationException("Некорректный пол.");
        if (age < 1 || age > 120)
            throw new ValidationException("Возраст должен быть от 1 до 120.");
        if (!Arrays.asList(ZODIAC_SIGNS).contains(zodiacSign))
            throw new ValidationException("Некорректный знак зодиака.");
        return repository.createUser(new User(UUID.randomUUID(), name.trim(), gender, age, zodiacSign));
    }

    public ArrayList<User> getUsers() {
        return repository.getUsers();
    }

    public User findUser(UUID id) {
        User user = repository.findUser(id);
        if (user == null) throw new UserNotFoundException("Пользователь не найден: " + id);
        return user;
    }

    public User requireUser(User user) {
        if (user == null) throw new UserNotFoundException("Сначала выберите пользователя.");
        return findUser(user.getId());
    }

}
