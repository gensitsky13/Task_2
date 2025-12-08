package tests.order;

import config.BaseTest;
import io.qameta.allure.Description;
import io.restassured.response.ValidatableResponse;
import model.OrderRequest;
import model.User;
import org.junit.After;
import org.junit.Test;
import util.UserGenerator;

import java.util.List;

import static org.hamcrest.Matchers.*;

public class UserOrdersTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    private List<String> getAnyIngredientIds() {
        return orderClient.getIngredients()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("data._id");
    }

    @Test
    @Description("Получение заказов авторизованного пользователя")
    public void shouldGetOrdersForAuthorizedUser() {
        User user = UserGenerator.getRandomUser();
        ValidatableResponse regResponse = userClient.createUser(user);
        accessToken = regResponse.extract().path("accessToken");
        regResponse.statusCode(200);

        // Создаём хотя бы один заказ
        List<String> ingredients = getAnyIngredientIds();
        OrderRequest orderRequest = new OrderRequest(ingredients.subList(0, 2));
        orderClient.createOrder(accessToken, orderRequest)
                .statusCode(200);

        // Получаем заказы
        ValidatableResponse ordersResponse = orderClient.getUserOrders(accessToken);

        ordersResponse.statusCode(200)
                .body("success", equalTo(true))
                .body("orders", not(empty()));
    }

    @Test
    @Description("Получение заказов неавторизованного пользователя")
    public void shouldNotGetOrdersForUnauthorizedUser() {
        ValidatableResponse response = orderClient.getUserOrders(null);

        response.statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("You should be authorised"));
    }
}