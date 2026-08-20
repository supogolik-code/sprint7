package api;

import client.OrderClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import java.util.Collections;

import static config.ApiConfig.BLACK;
import static config.ApiConfig.NON_EXISTING_ID;
import static config.ApiMessages.ORDER_NOT_FOUND;
import static config.ApiMessages.SEARCH_NOT_ENOUGH_DATA;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderGetByTrackTest {
    private final OrderClient orderClient = new OrderClient();
    private Integer track;

    @After
    public void tearDown() {
        if (track != null) {
            orderClient.cancelOrderByTrack(track);
        }
    }

    @DisplayName("Get order by track")
    @Description("Checks that an existing order can be received by track number.")
    @Test
    public void orderCanBeReceivedByTrack() {
        track = orderClient.createOrder(TestData.orderWithColors(Collections.singletonList(BLACK)))
                .then()
                .statusCode(SC_CREATED)
                .extract()
                .path("track");

        Response response = orderClient.getOrderByTrack(track);

        response.then()
                .statusCode(SC_OK)
                .body("order", notNullValue())
                .body("order.track", equalTo(track));
    }

    @DisplayName("Reject getting order without track")
    @Description("Checks that getting an order without track returns a bad request error.")
    @Test
    public void getOrderWithoutTrackReturnsBadRequest() {
        Response response = orderClient.getOrderWithoutTrack();

        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("code", equalTo(SC_BAD_REQUEST))
                .body("message", equalTo(SEARCH_NOT_ENOUGH_DATA));
    }

    @DisplayName("Reject getting order with wrong track")
    @Description("Checks that getting an order by a non-existent track returns a not found error.")
    @Test
    public void getOrderWithWrongTrackReturnsNotFound() {
        Response response = orderClient.getOrderByTrack(NON_EXISTING_ID);

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(ORDER_NOT_FOUND));
    }
}
