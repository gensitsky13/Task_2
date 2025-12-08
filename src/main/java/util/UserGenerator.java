package util;

import model.User;
import java.util.UUID;

public class UserGenerator {

    public static User getRandomUser() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                "user_" + unique + "@mail.ru",
                "password123",
                "User" + unique
        );
    }

    // пользователь без email
    public static User getUserWithoutEmail() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                null,
                "password123",
                "User" + unique
        );
    }

    // пользователь без пароля
    public static User getUserWithoutPassword() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                "user_" + unique + "@mail.ru",
                null,
                "User" + unique
        );
    }

    // пользователь без имени
    public static User getUserWithoutName() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                "user_" + unique + "@mail.ru",
                "password123",
                null
        );
    }
}