package api;

import client.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import static config.ApiMessages.COURIER_ACCOUNT_NOT_FOUND;
import static config.ApiMessages.COURIER_LOGIN_NOT_ENOUGH_DATA;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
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

    @DisplayName("Login courier")
    @Description("Checks that an existing courier can log in and the response contains an id.")
    @Test
    public void courierCanLoginAndResponseContainsId() {
        Courier courier = createCourierForTest();

        Response response = courierClient.loginCourier(courier.credentials());

        response.then()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @DisplayName("Reject login without login")
    @Description("Checks that courier login without login returns a bad request error.")
    @Test
    public void courierLoginWithoutLoginReturnsBadRequest() {
        Response response = courierClient.loginCourier(TestData.loginWithoutLogin());

        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("code", equalTo(SC_BAD_REQUEST))
                .body("message", equalTo(COURIER_LOGIN_NOT_ENOUGH_DATA));
    }

    @DisplayName("Reject login with wrong password")
    @Description("Checks that courier login with an incorrect password returns a not found error.")
    @Test
    public void courierLoginWithWrongPasswordReturnsNotFound() {
        Courier courier = createCourierForTest();
        CourierCredentials wrongCredentials = new CourierCredentials(courier.getLogin(), TestData.randomPassword());

        Response response = courierClient.loginCourier(wrongCredentials);

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(COURIER_ACCOUNT_NOT_FOUND));
    }

    @DisplayName("Reject login for non-existent courier")
    @Description("Checks that login with random non-existent courier credentials returns a not found error.")
    @Test
    public void nonExistentCourierCannotLogin() {
        Response response = courierClient.loginCourier(TestData.randomCourierCredentials());

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(COURIER_ACCOUNT_NOT_FOUND));
    }

    @Step("Создать курьера для теста логина")
    private Courier createCourierForTest() {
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
        return courier;
    }
}
