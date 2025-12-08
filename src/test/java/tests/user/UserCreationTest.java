package tests.user;

import config.BaseTest;
import io.qameta.allure.Description;
import io.restassured.response.ValidatableResponse;
import model.User;
import org.junit.After;
import org.junit.Test;
import util.UserGenerator;

import static org.hamcrest.Matchers.*;

public class UserCreationTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @Description("Создание уникального пользователя")
    public void shouldCreateUniqueUser() {
        User user = UserGenerator.getRandomUser();

        ValidatableResponse response = userClient.createUser(user);
        accessToken = response.extract().path("accessToken");

        response.statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail()))
                .body("accessToken", notNullValue());
    }

    @Test
    @Description("Создание пользователя, который уже зарегистрирован")
    public void shouldNotAllowCreateAlreadyRegisteredUser() {
        User user = UserGenerator.getRandomUser();

        // первый раз успешная регистрация
        ValidatableResponse first = userClient.createUser(user);
        accessToken = first.extract().path("accessToken");
        first.statusCode(200);

        // второй раз — ошибка
        ValidatableResponse second = userClient.createUser(user);

        second.statusCode(403)
                .body("success", equalTo(false))
                .body("message", containsString("already exists"));
    }

    @Test
    @Description("Создание пользователя без одного из обязательных полей (email)")
    public void shouldNotCreateUserWithoutRequiredFieldEmail() {
        User user = UserGenerator.getUserWithoutEmail();

        ValidatableResponse response = userClient.createUser(user);

        response.statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}