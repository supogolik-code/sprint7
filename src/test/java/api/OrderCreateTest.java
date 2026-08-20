package api;

import client.OrderClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import util.TestData;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static config.ApiConfig.BLACK;
import static config.ApiConfig.GREY;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest {
    private final OrderClient orderClient = new OrderClient();
    private final List<String> colors;
    private Integer track;

    public OrderCreateTest(List<String> colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "colors={0}")
    public static Collection<Object[]> getColors() {
        return Arrays.asList(new Object[][]{
                {Collections.singletonList(BLACK)},
                {Collections.singletonList(GREY)},
                {Arrays.asList(BLACK, GREY)},
                {null}
        });
    }

    @After
    public void tearDown() {
        if (track != null) {
            orderClient.cancelOrderByTrack(track);
        }
    }

    @DisplayName("Create order with color set")
    @Description("Checks that an order can be created with one color, two colors, or without colors.")
    @Test
    public void orderCanBeCreatedWithColorSet() {
        Response response = orderClient.createOrder(TestData.orderWithColors(colors));

        response.then()
                .statusCode(SC_CREATED)
                .body("track", notNullValue());

        track = response.then()
                .extract()
                .path("track");
    }
}
