package api;

import client.OrderClient;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import java.util.Collections;

import static config.ApiConfig.BLACK;
import static config.ApiConfig.NON_EXISTING_ID;
import static config.ApiMessages.ORDER_NOT_FOUND;
import static config.ApiMessages.SEARCH_NOT_ENOUGH_DATA;
import static config.StatusCodes.BAD_REQUEST;
import static config.StatusCodes.CREATED;
import static config.StatusCodes.NOT_FOUND;
import static config.StatusCodes.OK;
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

    @Test
    public void orderCanBeReceivedByTrack() {
        track = orderClient.createOrder(TestData.orderWithColors(Collections.singletonList(BLACK)))
                .then()
                .statusCode(CREATED)
                .extract()
                .path("track");

        Response response = orderClient.getOrderByTrack(track);

        response.then()
                .statusCode(OK)
                .body("order", notNullValue())
                .body("order.track", equalTo(track));
    }

    @Test
    public void getOrderWithoutTrackReturnsBadRequest() {
        Response response = orderClient.getOrderWithoutTrack();

        response.then()
                .statusCode(BAD_REQUEST)
                .body("code", equalTo(BAD_REQUEST))
                .body("message", equalTo(SEARCH_NOT_ENOUGH_DATA));
    }

    @Test
    public void getOrderWithWrongTrackReturnsNotFound() {
        Response response = orderClient.getOrderByTrack(NON_EXISTING_ID);

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(ORDER_NOT_FOUND));
    }
}
