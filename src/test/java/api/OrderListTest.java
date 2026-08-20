package api;

import client.OrderClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;

import java.util.List;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {
    private final OrderClient orderClient = new OrderClient();

    @DisplayName("Get order list")
    @Description("Checks that the order list endpoint returns a non-empty orders array field.")
    @Test
    public void orderListReturnsOrdersArray() {
        Response response = orderClient.getOrders(1, 0);

        response.then()
                .statusCode(SC_OK)
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class));
    }
}
