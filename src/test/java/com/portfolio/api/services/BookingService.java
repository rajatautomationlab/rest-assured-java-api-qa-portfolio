package com.portfolio.api.services;

import com.portfolio.api.constants.ApiEndpoints;
import com.portfolio.api.models.request.BookingRequest;
import com.portfolio.api.specs.RequestSpecFactory;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingService {

    public Response getAllBookings() {

        return given()
                .spec(RequestSpecFactory.baseSpec())
                .accept("application/json")
                .when()
                .get(ApiEndpoints.BOOKING);
    }

    public Response getBookingById(int bookingId) {

        return given()
                .spec(RequestSpecFactory.baseSpec())
                .accept("application/json")
                .pathParam("id", bookingId)
                .when()
                .get(ApiEndpoints.BOOKING_BY_ID);
    }

    public Response createBooking(BookingRequest booking) {

        return given()
                .spec(RequestSpecFactory.jsonSpec())
                .body(booking)
                .when()
                .post(ApiEndpoints.BOOKING);
    }

    public Response updateBooking(
            int bookingId,
            BookingRequest booking,
            String token) {

        return given()
                .spec(RequestSpecFactory.jsonSpec())
                .cookie("token", token)
                .pathParam("id", bookingId)
                .body(booking)
                .when()
                .put(ApiEndpoints.BOOKING_BY_ID);
    }

    public Response partiallyUpdateBooking(
            int bookingId,
            Map<String, Object> updates,
            String token) {

        return given()
                .spec(RequestSpecFactory.jsonSpec())
                .cookie("token", token)
                .pathParam("id", bookingId)
                .body(updates)
                .when()
                .patch(ApiEndpoints.BOOKING_BY_ID);
    }

    public Response deleteBooking(int bookingId, String token) {

        return given()
                .spec(RequestSpecFactory.baseSpec())
                .cookie("token", token)
                .pathParam("id", bookingId)
                .when()
                .delete(ApiEndpoints.BOOKING_BY_ID);
    }

    public Response filterBookings(
            String firstname,
            String lastname) {

        return given()
                .spec(RequestSpecFactory.baseSpec())
                .accept("application/json")                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when()
                .get(ApiEndpoints.BOOKING);
    }
}