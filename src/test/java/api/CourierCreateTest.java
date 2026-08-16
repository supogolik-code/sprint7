package api;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import static config.ApiMessages.COURIER_CREATE_NOT_ENOUGH_DATA;
import static config.ApiMessages.COURIER_LOGIN_ALREADY_USED;
import static config.StatusCodes.BAD_REQUEST;
import static config.StatusCodes.CONFLICT;
import static config.StatusCodes.CREATED;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest {
    private final CourierClient courierClient = new CourierClient();
    private Integer courierId;

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    public void courierCanBeCreated() {
        Courier courier = TestData.randomCourier();

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(CREATED)
                .body("ok", equalTo(true));

        courierId = courierClient.loginCourier(courier.credentials())
                .then()
                .extract()
                .path("id");
    }

    @Test
    public void courierWithExistingLoginCannotBeCreated() {
        Courier courier = TestData.randomCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(CREATED)
                .body("ok", equalTo(true));
        courierId = courierClient.loginCourier(courier.credentials())
                .then()
                .extract()
                .path("id");

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(CONFLICT)
                .body("code", equalTo(CONFLICT))
                .body("message", equalTo(COURIER_LOGIN_ALREADY_USED));
    }

    @Test
    public void courierWithoutLoginCannotBeCreated() {
        Response response = courierClient.createCourier(TestData.courierWithoutLogin());

        response.then()
                .statusCode(BAD_REQUEST)
                .body("code", equalTo(BAD_REQUEST))
                .body("message", equalTo(COURIER_CREATE_NOT_ENOUGH_DATA));
    }

    @Test
    public void courierWithoutPasswordCannotBeCreated() {
        Response response = courierClient.createCourier(TestData.courierWithoutPassword());

        response.then()
                .statusCode(BAD_REQUEST)
                .body("code", equalTo(BAD_REQUEST))
                .body("message", equalTo(COURIER_CREATE_NOT_ENOUGH_DATA));
    }
}
