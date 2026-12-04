package com.portfolio.api.testdata;

import com.portfolio.api.models.request.BookingDates;
import com.portfolio.api.models.request.BookingRequest;

import java.time.LocalDate;
import java.util.UUID;

public final class BookingDataFactory {

    private BookingDataFactory() {
    }

    public static BookingRequest createValidBooking() {

        String uniqueId = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        LocalDate checkin = LocalDate.now().plusDays(7);
        LocalDate checkout = checkin.plusDays(5);

        return new BookingRequest(
                "QAUser" + uniqueId,
                "Automation",
                2500,
                true,
                new BookingDates(
                        checkin.toString(),
                        checkout.toString()
                ),
                "Breakfast"
        );
    }

    public static BookingRequest createUpdatedBooking(
            BookingRequest original) {

        return new BookingRequest(
                original.firstname(),
                "UpdatedAutomation",
                3500,
                false,
                original.bookingdates(),
                "Dinner"
        );
    }
}