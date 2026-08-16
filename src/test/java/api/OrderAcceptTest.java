package api;

import client.CourierClient;
import client.OrderClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Courier;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import static config.ApiConfig.NON_EXISTING_ID;
import static config.ApiMessages.COURIER_ID_DOES_NOT_EXIST;
import static config.ApiMessages.NOT_FOUND_MESSAGE;
import static config.ApiMessages.ORDER_ID_DOES_NOT_EXIST;
import static config.ApiMessages.SEARCH_NOT_ENOUGH_DATA;
import static config.ApiConfig.BLACK;
import static config.StatusCodes.BAD_REQUEST;
import static config.StatusCodes.CREATED;
import static config.StatusCodes.NOT_FOUND;
import static config.StatusCodes.OK;
import static org.hamcrest.Matchers.equalTo;

import java.util.Collections;

public class OrderAcceptTest {
    private final CourierClient courierClient = new CourierClient();
    private final OrderClient orderClient = new OrderClient();
    private Integer courierId;
    private Integer track;
    private Integer orderId;
    private boolean orderAccepted;

    @After
    public void tearDown() {
        if (orderAccepted && orderId != null) {
            orderClient.finishOrder(orderId);
        }
        if (!orderAccepted && track != null) {
            orderClient.cancelOrderByTrack(track);
        }
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    public void orderCanBeAccepted() {
        createCourierForTest();
        createOrderForTest();

        Response response = orderClient.acceptOrder(orderId, courierId);
        orderAccepted = true;

        response.then()
                .statusCode(OK)
                .body("ok", equalTo(true));
    }

    @Test
    public void acceptOrderWithoutCourierIdReturnsBadRequest() {
        createOrderForTest();

        Response response = orderClient.acceptOrderWithoutCourierId(orderId);

        response.then()
                .statusCode(BAD_REQUEST)
                .body("code", equalTo(BAD_REQUEST))
                .body("message", equalTo(SEARCH_NOT_ENOUGH_DATA));
    }

    @Test
    public void acceptOrderWithWrongCourierIdReturnsNotFound() {
        createOrderForTest();

        Response response = orderClient.acceptOrder(orderId, NON_EXISTING_ID);

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(COURIER_ID_DOES_NOT_EXIST));
    }

    @Test
    public void acceptOrderWithoutOrderIdReturnsNotFound() {
        createCourierForTest();

        Response response = orderClient.acceptOrderWithoutOrderId(courierId);

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(NOT_FOUND_MESSAGE));
    }

    @Test
    public void acceptOrderWithWrongOrderIdReturnsNotFound() {
        createCourierForTest();

        Response response = orderClient.acceptOrder(NON_EXISTING_ID, courierId);

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(ORDER_ID_DOES_NOT_EXIST));
    }

    @Step("Создать курьера для теста принятия заказа")
    private void createCourierForTest() {
        Courier courier = TestData.randomCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(CREATED)
                .body("ok", equalTo(true));
        courierId = courierClient.loginCourier(courier.credentials())
                .then()
                .statusCode(OK)
                .extract()
                .path("id");
    }

    @Step("Создать заказ для теста принятия заказа")
    private void createOrderForTest() {
        Response createResponse = orderClient.createOrder(TestData.orderWithColors(Collections.singletonList(BLACK)));
        track = createResponse.then()
                .statusCode(CREATED)
                .extract()
                .path("track");
        orderId = orderClient.getOrderByTrack(track)
                .then()
                .statusCode(OK)
                .extract()
                .path("order.id");
    }
}
