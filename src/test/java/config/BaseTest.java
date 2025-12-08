package config;

import client.OrderClient;
import client.UserClient;
import io.restassured.RestAssured;
import org.junit.Before;

public abstract class BaseTest {

    protected UserClient userClient;
    protected OrderClient orderClient;

    @Before
    public void setUp() {
        // актуальный стенд
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";

        userClient = new UserClient();
        orderClient = new OrderClient();
    }
}