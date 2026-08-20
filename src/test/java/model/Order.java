package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private String firstName;
    private String lastName;
    private String address;
    private int metroStation;
    private String phone;
    private int rentTime;
    private String deliveryDate;
    private String comment;
    private List<String> color;

    public Order(String firstName, String lastName, String address, int metroStation, String phone,
                 int rentTime, String deliveryDate, String comment, List<String> color) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.metroStation = metroStation;
        this.phone = phone;
        this.rentTime = rentTime;
        this.deliveryDate = deliveryDate;
        this.comment = comment;
        this.color = color;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("firstName", firstName);
        body.put("lastName", lastName);
        body.put("address", address);
        body.put("metroStation", metroStation);
        body.put("phone", phone);
        body.put("rentTime", rentTime);
        body.put("deliveryDate", deliveryDate);
        body.put("comment", comment);
        if (color != null) {
            body.put("color", color);
        }
        return body;
    }
}
