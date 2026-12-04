package com.portfolio.api.models.response;

import com.portfolio.api.models.request.BookingRequest;

public record BookingResponse(
        Integer bookingid,
        BookingRequest booking
) {
}