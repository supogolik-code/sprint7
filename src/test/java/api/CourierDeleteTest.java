package api;

import client.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.Courier;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import util.TestData;

import static config.ApiConfig.NON_EXISTING_ID;
import static config.ApiMessages.COURIER_NOT_FOUND_BY_ID;
import static config.ApiMessages.NOT_FOUND_MESSAGE;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;

public class CourierDeleteTest {
    private final CourierClient courierClient = new CourierClient();
    private Integer courierId;

    @Before
    public void setUp() {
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

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @DisplayName("Delete courier")
    @Description("Checks that an existing courier can be deleted by id.")
    @Test
    public void courierCanBeDeleted() {
        Response response = courierClient.deleteCourier(courierId);
        courierId = null;

        response.then()
                .statusCode(SC_OK)
                .body("ok", equalTo(true));
    }

    @DisplayName("Reject deleting non-existent courier")
    @Description("Checks that deleting a courier with a non-existent id returns a not found error.")
    @Test
    public void deleteNonExistentCourierReturnsNotFound() {
        Response response = courierClient.deleteCourier(NON_EXISTING_ID);

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(COURIER_NOT_FOUND_BY_ID));
    }

    @DisplayName("Reject deleting courier without id")
    @Description("Checks that deleting a courier without id returns a not found error.")
    @Test
    public void deleteCourierWithoutIdReturnsNotFound() {
        Response response = courierClient.deleteCourierWithoutId();

        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("code", equalTo(SC_NOT_FOUND))
                .body("message", equalTo(NOT_FOUND_MESSAGE));
    }
}
