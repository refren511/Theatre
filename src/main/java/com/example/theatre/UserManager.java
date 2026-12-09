package com.example.theatre;

import java.util.ArrayList;
import java.util.List;

public class UserManager {

    private static final String FILE = "users.txt";

    public static void initialize() {
        if (TextFile.read(FILE).isEmpty()) {
            List<String> users = new ArrayList<>();

            users.add("admin;admin;admin;false");
            users.add("cashier;cashier;cashier;false");
            users.add("viewer;viewer;viewer;false");

            TextFile.write(FILE, users);
        }
    }

    public static List<User> getAll() {
        List<User> users = new ArrayList<>();

        for (String line : TextFile.read(FILE)) {
            String[] parts = line.split(";", -1);

            if (parts.length >= 3) {
                boolean blocked = parts.length > 3 && Boolean.parseBoolean(parts[3]);

                User user = new User(
                        parts[0],
                        parts[1],
                        parts[2],
                        blocked
                );

                users.add(user);
            }
        }

        return users;
    }

    public static User authenticate(String login, String password) {
        for (User user : getAll()) {
            if (user.getLogin().equals(login)
                    && user.getPassword().equals(password)) {

                if (user.isBlocked()) {
                    throw new IllegalStateException(
                            "Учётная запись заблокирована администратором."
                    );
                }

                return user;
            }
        }

        return null;
    }

    public static boolean exists(String login) {
        for (User user : getAll()) {
            if (user.getLogin().equalsIgnoreCase(login)) {
                return true;
            }
        }

        return false;
    }

    public static void register(String login, String password) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Введите логин.");
        }

        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Пароль должен содержать не менее 4 символов.");
        }

        if (exists(login)) {
            throw new IllegalArgumentException("Такой логин уже занят.");
        }

        TextFile.append(
                FILE,
                TextFile.clean(login) + ";"
                        + TextFile.clean(password) + ";viewer;false"
        );
    }

    public static void setBlocked(String login, boolean blocked) {
        List<String> lines = new ArrayList<>();

        for (User user : getAll()) {
            boolean userBlocked = user.getLogin().equals(login)
                    ? blocked
                    : user.isBlocked();

            lines.add(
                    user.getLogin() + ";"
                            + user.getPassword() + ";"
                            + user.getRole() + ";"
                            + userBlocked
            );
        }

        TextFile.write(FILE, lines);
    }
}
