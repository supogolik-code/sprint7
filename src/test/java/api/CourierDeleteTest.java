package api;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import static config.ApiConfig.NON_EXISTING_ID;
import static config.ApiMessages.COURIER_NOT_FOUND_BY_ID;
import static config.ApiMessages.NOT_FOUND_MESSAGE;
import static config.StatusCodes.CREATED;
import static config.StatusCodes.NOT_FOUND;
import static config.StatusCodes.OK;
import static org.hamcrest.Matchers.equalTo;

public class CourierDeleteTest {
    private final CourierClient courierClient = new CourierClient();
    private Integer courierId;

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    public void courierCanBeDeleted() {
        Courier courier = TestData.randomCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(CREATED)
                .body("ok", equalTo(true));
        courierId = courierClient.loginCourier(courier.credentials())
                .then()
                .extract()
                .path("id");

        Response response = courierClient.deleteCourier(courierId);
        courierId = null;

        response.then()
                .statusCode(OK)
                .body("ok", equalTo(true));
    }

    @Test
    public void deleteNonExistentCourierReturnsNotFound() {
        Response response = courierClient.deleteCourier(NON_EXISTING_ID);

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(COURIER_NOT_FOUND_BY_ID));
    }

    @Test
    public void deleteCourierWithoutIdReturnsNotFound() {
        Response response = courierClient.deleteCourierWithoutId();

        response.then()
                .statusCode(NOT_FOUND)
                .body("code", equalTo(NOT_FOUND))
                .body("message", equalTo(NOT_FOUND_MESSAGE));
    }
}
