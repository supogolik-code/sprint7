package util;

import io.qameta.allure.Step;
import model.Courier;
import model.CourierCredentials;
import model.Order;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TestData {
    private static final String LOGIN_PREFIX = "courier_";
    private static final String PASSWORD_PREFIX = "password_";
    private static final String FIRST_NAME_PREFIX = "first_name_";
    private static final String CUSTOMER_FIRST_NAME = "TestName";
    private static final String CUSTOMER_LAST_NAME = "TestLastName";
    private static final String CUSTOMER_ADDRESS = "Test address, 1";
    private static final int METRO_STATION = 4;
    private static final String CUSTOMER_PHONE = "+7 800 355 35 35";
    private static final int RENT_TIME = 3;
    private static final String COMMENT = "Test order";

    private TestData() {
    }

    @Step("Сгенерировать уникального курьера")
    public static Courier randomCourier() {
        String suffix = uniqueSuffix();
        return new Courier(LOGIN_PREFIX + suffix, PASSWORD_PREFIX + suffix, FIRST_NAME_PREFIX + suffix);
    }

    @Step("Сгенерировать данные несуществующего курьера")
    public static CourierCredentials randomCourierCredentials() {
        String suffix = uniqueSuffix();
        return new CourierCredentials(LOGIN_PREFIX + suffix, PASSWORD_PREFIX + suffix);
    }

    @Step("Сгенерировать пароль, который не принадлежит курьеру")
    public static String randomPassword() {
        return PASSWORD_PREFIX + uniqueSuffix();
    }

    @Step("Сформировать тело курьера без логина")
    public static Map<String, Object> courierWithoutLogin() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("password", PASSWORD_PREFIX + uniqueSuffix());
        body.put("firstName", FIRST_NAME_PREFIX + uniqueSuffix());
        return body;
    }

    @Step("Сформировать тело курьера без пароля")
    public static Map<String, Object> courierWithoutPassword() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("login", LOGIN_PREFIX + uniqueSuffix());
        body.put("firstName", FIRST_NAME_PREFIX + uniqueSuffix());
        return body;
    }

    @Step("Сформировать тело логина без логина")
    public static Map<String, Object> loginWithoutLogin() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("password", PASSWORD_PREFIX + uniqueSuffix());
        return body;
    }

    @Step("Сформировать заказ с цветами: {colors}")
    public static Map<String, Object> orderWithColors(List<String> colors) {
        return new Order(
                CUSTOMER_FIRST_NAME,
                CUSTOMER_LAST_NAME,
                CUSTOMER_ADDRESS,
                METRO_STATION,
                CUSTOMER_PHONE,
                RENT_TIME,
                LocalDate.now().plusDays(3).toString(),
                COMMENT,
                colors
        ).toMap();
    }

    private static String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
