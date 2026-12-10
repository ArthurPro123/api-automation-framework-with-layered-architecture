package com.codesn.payloads;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BookingResponse {

    @JsonProperty
    private int bookingid;
    @JsonProperty
    private Booking booking;

    public int getBookingId() {
        return bookingid;
    }

    public Booking getBooking() {
        return booking;
    }

}
