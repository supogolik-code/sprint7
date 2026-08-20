package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderClient extends BaseClient {
    private static final String ORDERS = "/orders";
    private static final String ORDER_TRACK = "/orders/track";
    private static final String ORDER_ACCEPT = "/orders/accept";
    private static final String ORDER_CANCEL = "/orders/cancel";
    private static final String ORDER_FINISH = "/orders/finish";

    @Step("Создать заказ")
    public Response createOrder(Map<String, Object> order) {
        return given()
                .spec(requestSpec())
                .body(order)
                .when()
                .post(ORDERS);
    }

    @Step("Получить список заказов")
    public Response getOrders(int limit, int page) {
        return given()
                .spec(requestSpec())
                .queryParam("limit", limit)
                .queryParam("page", page)
                .when()
                .get(ORDERS);
    }

    @Step("Получить заказ по track: {track}")
    public Response getOrderByTrack(int track) {
        return given()
                .spec(requestSpec())
                .queryParam("t", track)
                .when()
                .get(ORDER_TRACK);
    }

    @Step("Получить заказ без track")
    public Response getOrderWithoutTrack() {
        return given()
                .spec(requestSpec())
                .when()
                .get(ORDER_TRACK);
    }

    @Step("Принять заказ {orderId} курьером {courierId}")
    public Response acceptOrder(int orderId, int courierId) {
        return given()
                .spec(requestSpec())
                .queryParam("courierId", courierId)
                .when()
                .put(ORDER_ACCEPT + "/" + orderId);
    }

    @Step("Принять заказ {orderId} без id курьера")
    public Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .spec(requestSpec())
                .when()
                .put(ORDER_ACCEPT + "/" + orderId);
    }

    @Step("Принять заказ без id заказа курьером {courierId}")
    public Response acceptOrderWithoutOrderId(int courierId) {
        return given()
                .spec(requestSpec())
                .queryParam("courierId", courierId)
                .when()
                .put(ORDER_ACCEPT + "/");
    }

    @Step("Отменить заказ по track: {track}")
    public Response cancelOrderByTrack(int track) {
        return given()
                .spec(requestSpec())
                .queryParam("track", track)
                .when()
                .put(ORDER_CANCEL);
    }

    @Step("Завершить заказ по id: {orderId}")
    public Response finishOrder(int orderId) {
        return given()
                .spec(requestSpec())
                .when()
                .put(ORDER_FINISH + "/" + orderId);
    }
}
