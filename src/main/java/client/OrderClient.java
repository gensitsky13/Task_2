package client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import model.OrderRequest;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final String ORDERS_PATH = "/api/orders";
    private static final String INGREDIENTS_PATH = "/api/ingredients";

    @Step("Создать заказ с авторизацией")
    public ValidatableResponse createOrder(String token, OrderRequest orderRequest) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", token)
                .body(orderRequest)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Создать заказ без авторизации")
    public ValidatableResponse createOrderWithoutAuth(OrderRequest orderRequest) {
        return given()
                .header("Content-type", "application/json")
                .body(orderRequest)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Получить заказы пользователя")
    public ValidatableResponse getUserOrders(String token) {
        RequestSpecification request = given();

        if (token != null) {
            request.header("Authorization", token);
        }

        return request
                .when()
                .get(ORDERS_PATH)
                .then();
    }

    @Step("Получить список ингредиентов")
    public ValidatableResponse getIngredients() {
        return given()
                .when()
                .get(INGREDIENTS_PATH)
                .then();
    }
}