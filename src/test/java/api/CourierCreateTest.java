package api;

import client.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.Courier;
import org.junit.After;
import org.junit.Test;
import util.TestData;

import static config.ApiMessages.COURIER_CREATE_NOT_ENOUGH_DATA;
import static config.ApiMessages.COURIER_LOGIN_ALREADY_USED;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_CONFLICT;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest {
    private final CourierClient courierClient = new CourierClient();
    private Courier createdCourier;

    @After
    public void tearDown() {
        if (createdCourier == null) {
            return;
        }
        Integer courierId = courierClient.loginCourier(createdCourier.credentials())
                .then()
                .extract()
                .path("id");
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @DisplayName("Create courier")
    @Description("Checks that a courier can be created with unique valid credentials.")
    @Test
    public void courierCanBeCreated() {
        Courier courier = TestData.randomCourier();

        Response response = courierClient.createCourier(courier);
        createdCourier = courier;

        response.then()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
    }

    @DisplayName("Reject duplicate courier login")
    @Description("Checks that a courier cannot be created with a login that is already used.")
    @Test
    public void courierWithExistingLoginCannotBeCreated() {
        Courier courier = TestData.randomCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
        createdCourier = courier;

        Response response = courierClient.createCourier(courier);

        response.then()
                .statusCode(SC_CONFLICT)
                .body("code", equalTo(SC_CONFLICT))
                .body("message", equalTo(COURIER_LOGIN_ALREADY_USED));
    }

    @DisplayName("Reject courier without login")
    @Description("Checks that courier creation without login returns a bad request error.")
    @Test
    public void courierWithoutLoginCannotBeCreated() {
        Response response = courierClient.createCourier(TestData.courierWithoutLogin());

        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("code", equalTo(SC_BAD_REQUEST))
                .body("message", equalTo(COURIER_CREATE_NOT_ENOUGH_DATA));
    }

    @DisplayName("Reject courier without password")
    @Description("Checks that courier creation without password returns a bad request error.")
    @Test
    public void courierWithoutPasswordCannotBeCreated() {
        Response response = courierClient.createCourier(TestData.courierWithoutPassword());

        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("code", equalTo(SC_BAD_REQUEST))
                .body("message", equalTo(COURIER_CREATE_NOT_ENOUGH_DATA));
    }
}
