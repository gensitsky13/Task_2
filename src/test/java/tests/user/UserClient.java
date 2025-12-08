package tests.user;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import model.User;
import model.UserCredentials;

import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String REGISTER_PATH = "/api/auth/register";
    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String USER_PATH = "/api/auth/user";

    public UserClient() {
        // пустой конструктор
    }

    @Step("Создать пользователя")
    public ValidatableResponse createUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(REGISTER_PATH)
                .then();
    }

    @Step("Логин пользователя")
    public ValidatableResponse login(UserCredentials creds) {
        return given()
                .header("Content-type", "application/json")
                .body(creds)
                .when()
                .post(LOGIN_PATH)
                .then();
    }

    @Step("Обновить данные пользователя")
    public ValidatableResponse updateUser(String token, User newData) {
        // базовый запрос с телом
        RequestSpecification request = given()
                .header("Content-type", "application/json")
                .body(newData);

        // если есть токен — добавляем Authorization
        if (token != null) {
            request.header("Authorization", token);
        }

        return request
                .when()
                .patch(USER_PATH)
                .then();
    }

    @Step("Удалить пользователя")
    public ValidatableResponse delete(String token) {
        return given()
                .header("Authorization", token)
                .when()
                .delete(USER_PATH)
                .then();
    }
}