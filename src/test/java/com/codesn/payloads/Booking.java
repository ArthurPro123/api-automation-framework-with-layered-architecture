package com.codesn.payloads;

// import com.fasterxml.jackson.annotation.JsonIgnoreType;
import com.fasterxml.jackson.annotation.JsonProperty;

// @JsonIgnoreType
public class Booking {

  @JsonProperty private int roomid;
  @JsonProperty private String firstname;
  @JsonProperty private String lastname;
  @JsonProperty private String email;
  @JsonProperty private String phone;
  @JsonProperty private int totalprice;
  @JsonProperty private boolean depositpaid;
  @JsonProperty private BookingDates bookingdates;
  @JsonProperty private String additionalneeds;


  // Constructor 1 - default constructor required by Jackson
  public Booking() {}

  // Constructor 2 - with roomid
  public Booking(int roomid, String firstname, String lastname, 
    String email, String phone, int totalprice,
    boolean depositpaid, BookingDates bookingdates, String additionalneeds) {

    this.roomid = roomid;
    this.firstname = firstname;
    this.lastname = lastname;
    this.email = email;
    this.phone = phone;
    this.totalprice = totalprice;
    this.depositpaid = depositpaid;
    this.bookingdates = bookingdates;
    this.additionalneeds = additionalneeds;
  }

  // Constructor 3 - without roomid
  public Booking(String firstname, String lastname, 
    String email, String phone, int totalprice, 
    boolean depositpaid, BookingDates bookingdates, String additionalneeds) {

    this.firstname = firstname;
    this.lastname = lastname;
    this.email = email;
    this.phone = phone;
    this.totalprice = totalprice;
    this.depositpaid = depositpaid;
    this.bookingdates = bookingdates;
    this.additionalneeds = additionalneeds;
  }


  /* Can work without the following, as BookingRequestsIT.java gets the room id from BookingResponse.java */

  // public int getRoomid() {
  // return roomid;
  // }
  // public String getFirstname() {
  // return firstname;
  // }
  // public String getLastname() {
  // return lastname;
  // }
  // public String getEmail() {
  // return email;
  // }
  // public String getPhone() {
  // return phone;
  // }
  // public int getTotalprice() {
  // return totalprice;
  // }
  // public boolean isDepositpaid() {
  // return depositpaid;
  // }
  // public BookingDates getBookingdates() {
  // return bookingdates;
  // }
  // public String getAdditionalneeds() {
  // return additionalneeds;
  // }

}
