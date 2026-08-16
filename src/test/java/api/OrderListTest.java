package api;

import client.OrderClient;
import io.restassured.response.Response;
import org.junit.Test;

import java.util.List;

import static config.StatusCodes.OK;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {
    private final OrderClient orderClient = new OrderClient();

    @Test
    public void orderListReturnsOrdersArray() {
        Response response = orderClient.getOrders(1, 0);

        response.then()
                .statusCode(OK)
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class));
    }
}
