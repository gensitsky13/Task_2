package tests.user;

import config.BaseTest;
import io.qameta.allure.Description;
import io.restassured.response.ValidatableResponse;
import model.User;
import model.UserCredentials;
import org.junit.After;
import org.junit.Test;
import util.UserGenerator;

import static org.hamcrest.Matchers.*;

public class UserLoginTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @Description("Логин под существующим пользователем")
    public void shouldLoginWithValidCredentials() {
        User user = UserGenerator.getRandomUser();

        ValidatableResponse regResponse = userClient.createUser(user);
        regResponse.statusCode(200)
                .body("success", equalTo(true));

        accessToken = regResponse.extract().path("accessToken");

        ValidatableResponse loginResponse =
                userClient.login(UserCredentials.from(user));

        loginResponse.statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("accessToken", notNullValue());
    }

    @Test
    @Description("Логин с неверным паролем")
    public void shouldNotLoginWithWrongPassword() {
        User user = UserGenerator.getRandomUser();

        ValidatableResponse regResponse = userClient.createUser(user);
        regResponse.statusCode(200);
        accessToken = regResponse.extract().path("accessToken");

        UserCredentials wrong =
                new UserCredentials(user.getEmail(), "wrongPassword");

        ValidatableResponse loginResponse =
                userClient.login(wrong);

        loginResponse.statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("email or password are incorrect"));
    }
}