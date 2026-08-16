package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class CourierClient extends BaseClient {
    private static final String COURIER = "/courier";
    private static final String COURIER_LOGIN = "/courier/login";

    @Step("Создать курьера")
    public Response createCourier(Courier courier) {
        return given()
                .spec(requestSpec())
                .body(courier)
                .when()
                .post(COURIER);
    }

    @Step("Создать курьера с неполным телом запроса")
    public Response createCourier(Map<String, Object> body) {
        return given()
                .spec(requestSpec())
                .body(body)
                .when()
                .post(COURIER);
    }

    @Step("Авторизовать курьера")
    public Response loginCourier(CourierCredentials credentials) {
        return given()
                .spec(requestSpec())
                .body(credentials)
                .when()
                .post(COURIER_LOGIN);
    }

    @Step("Авторизовать курьера с неполным телом запроса")
    public Response loginCourier(Map<String, Object> body) {
        return given()
                .spec(requestSpec())
                .body(body)
                .when()
                .post(COURIER_LOGIN);
    }

    @Step("Удалить курьера по id: {id}")
    public Response deleteCourier(int id) {
        return given()
                .spec(requestSpec())
                .when()
                .delete(COURIER + "/" + id);
    }

    @Step("Удалить курьера без id")
    public Response deleteCourierWithoutId() {
        return given()
                .spec(requestSpec())
                .when()
                .delete(COURIER + "/");
    }
}
