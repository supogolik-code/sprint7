package api;

import client.CourierClient;
import client.OrderClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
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
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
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

    @DisplayName("Accept order")
    @Description("Checks that an existing courier can accept an existing order.")
    @Test
    public void orderCanBeAccepted() {
        createCourierForTest();
        createOrderForTest();

        Response response = orderClient.acceptOrder(orderId, courierId);
        orderAccepted = true;

        response.then()
                .statusCode(SC_OK)
                .body("ok", equalTo(true));
    }

    @DisplayName("Reject accepting order without courier id")
    @Description("Checks that accepting an order without courier id returns a bad request error.")
    @Test
    public void acceptOrderWithoutCourierIdReturnsBadRequest() {
        createOrderForTest();

        Response response = orderClient.acceptOrderWithoutCourierId(orderId);

        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("code", equalTo(SC_BAD_REQUEST))
                .body("message", equalTo(SEARCH_NOT_ENOUGH_DATA));
    }

    @DisplayName("Reject accepting order with wrong courier id")
    @Description("Checks that accepting an order with a non-existent courier id returns a not found error.")
    @Test
    public void acceptOrderWithWrongCourierIdReturnsNotFound() {
        createOrderForTest();

        Response response = orderClient.acceptOrder(orderId, NON_EXISTING_ID);

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(COURIER_ID_DOES_NOT_EXIST));
    }

    @DisplayName("Reject accepting order without order id")
    @Description("Checks that accepting an order without order id returns a not found error.")
    @Test
    public void acceptOrderWithoutOrderIdReturnsNotFound() {
        createCourierForTest();

        Response response = orderClient.acceptOrderWithoutOrderId(courierId);

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(NOT_FOUND_MESSAGE));
    }

    @DisplayName("Reject accepting order with wrong order id")
    @Description("Checks that accepting an order with a non-existent order id returns a not found error.")
    @Test
    public void acceptOrderWithWrongOrderIdReturnsNotFound() {
        createCourierForTest();

        Response response = orderClient.acceptOrder(NON_EXISTING_ID, courierId);

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(ORDER_ID_DOES_NOT_EXIST));
    }

    @Step("Создать курьера для теста принятия заказа")
    private void createCourierForTest() {
        Courier courier = TestData.randomCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
        courierId = courierClient.loginCourier(courier.credentials())
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("id");
    }

    @Step("Создать заказ для теста принятия заказа")
    private void createOrderForTest() {
        Response createResponse = orderClient.createOrder(TestData.orderWithColors(Collections.singletonList(BLACK)));
        track = createResponse.then()
                .statusCode(SC_CREATED)
                .extract()
                .path("track");
        orderId = orderClient.getOrderByTrack(track)
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("order.id");
    }
}
