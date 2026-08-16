package api;

import client.CourierClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import static config.ApiMessages.COURIER_ACCOUNT_NOT_FOUND;
import static config.ApiMessages.COURIER_LOGIN_NOT_ENOUGH_DATA;
import static config.StatusCodes.BAD_REQUEST;
import static config.StatusCodes.CREATED;
import static config.StatusCodes.NOT_FOUND;
import static config.StatusCodes.OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTest {
    private final CourierClient courierClient = new CourierClient();
    private Integer courierId;

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    public void courierCanLoginAndResponseContainsId() {
        Courier courier = createCourierForTest();

        Response response = courierClient.loginCourier(courier.credentials());

        response.then()
                .statusCode(OK)
                .body("id", notNullValue());
    }

    @Test
    public void courierLoginWithoutLoginReturnsBadRequest() {
        Response response = courierClient.loginCourier(TestData.loginWithoutLogin());

        response.then()
                .statusCode(BAD_REQUEST)
                .body("code", equalTo(BAD_REQUEST))
                .body("message", equalTo(COURIER_LOGIN_NOT_ENOUGH_DATA));
    }

    @Test
    public void courierLoginWithWrongPasswordReturnsNotFound() {
        Courier courier = createCourierForTest();
        CourierCredentials wrongCredentials = new CourierCredentials(courier.getLogin(), TestData.randomPassword());

        Response response = courierClient.loginCourier(wrongCredentials);

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(COURIER_ACCOUNT_NOT_FOUND));
    }

    @Test
    public void nonExistentCourierCannotLogin() {
        Response response = courierClient.loginCourier(TestData.randomCourierCredentials());

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(COURIER_ACCOUNT_NOT_FOUND));
    }

    @Step("Создать курьера для теста логина")
    private Courier createCourierForTest() {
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
        return courier;
    }
}
