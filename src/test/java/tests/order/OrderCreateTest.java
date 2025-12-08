package tests.order;

import config.BaseTest;
import io.qameta.allure.Description;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import model.OrderRequest;
import model.User;
import org.junit.After;
import org.junit.Test;
import util.UserGenerator;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class OrderCreateTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    private List<String> getAnyIngredientIds() {
        ValidatableResponse resp = orderClient.getIngredients();
        resp.statusCode(200);

        JsonPath json = resp.extract().body().jsonPath();
        List<String> ids = json.getList("data._id");

        // В реальном API тут всегда есть хотя бы несколько ингредиентов.
        return ids.subList(0, Math.min(2, ids.size()));
    }

    @Test
    @Description("Создание заказа с авторизацией и ингредиентами")
    public void shouldCreateOrderWithAuthAndIngredients() {
        User user = UserGenerator.getRandomUser();

        ValidatableResponse regResponse = userClient.createUser(user);
        accessToken = regResponse.extract().path("accessToken");
        regResponse.statusCode(200);

        List<String> ingredients = getAnyIngredientIds();
        OrderRequest orderRequest = new OrderRequest(ingredients);

        ValidatableResponse orderResponse = orderClient.createOrder(accessToken, orderRequest);

        orderResponse.statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Description("Создание заказа без авторизации, но с ингредиентами")
    public void shouldCreateOrderWithoutAuthButWithIngredientsIfAllowed() {
        List<String> ingredients = getAnyIngredientIds();
        OrderRequest orderRequest = new OrderRequest(ingredients);

        ValidatableResponse orderResponse = orderClient.createOrderWithoutAuth(orderRequest);

        // В тренажёре заказ без авторизации обычно тоже возможен (проверь по документации)
        orderResponse.statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Description("Создание заказа без ингредиентов")
    public void shouldNotCreateOrderWithoutIngredients() {
        OrderRequest orderRequest = new OrderRequest(Collections.emptyList());

        ValidatableResponse orderResponse = orderClient.createOrderWithoutAuth(orderRequest);

        orderResponse.statusCode(400)
                .body("success", equalTo(false))
                .body("message", containsString("Ingredient ids must be provided"));
    }

    @Test
    @Description("Создание заказа с неверным хешем ингредиентов")
    public void shouldNotCreateOrderWithWrongIngredientHash() {
        OrderRequest orderRequest = new OrderRequest(
                Collections.singletonList("invalid_ingredient_hash")
        );

        ValidatableResponse response = orderClient.createOrderWithoutAuth(orderRequest);

        // В реальном API может быть 400, 500 или другое — смотри документацию
        response.statusCode(anyOf(equalTo(400), equalTo(500)));
    }
}
