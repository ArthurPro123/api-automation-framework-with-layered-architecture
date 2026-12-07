
# API Automation Framework with Layered Architecture

This is a maintainable, scalable Java-based framework for automated API testing built with **JUnit 5** and **Jackson**.

The framework follows the layered architecture pattern (**Payloads - Requests - Checks**) described in *Testing Web APIs* by Mark Winteringham. The **Requests** layer currently uses **Rest-Assured**.



## Attribution & License

This project is based on the framework originally presented in: 

> **Testing Web APIs** – Mark Winteringham  
> Original example code available at: https://github.com/mwinteringham/api-framework

The original work is licensed under the **MIT License**.  
All modifications and new code in this repository are also released under the MIT License.



## Goals of This Framework

- Act as change detectors for critical API risks
- Prioritize automation based on business/technical risk
- Keep automation code maintainable and easy to read
- Complement (not replace) exploratory testing



## Key Features

- Clean separation of concerns using the **Checks / Requests / Payloads** model
- Reusable `BaseApi` class for shared configuration (base URL, headers, etc.)
- Support for authentication flows
- Maven Failsafe integration for running checks as integration tests (`*IT`)
- `utils/ApiLogger` — provides clean, structured logging for API responses and JSON payloads
- `utils/WaitForService` — ensures the API is ready before tests run by polling a URL, with configurable timeout (useful in CI/CD)



## Tech Stack

- Java 17+
- Maven
- JUnit 5 (Jupiter)
- Rest-Assured 4.3.3+
- Jackson (databind + jsr310)



## Project Structure

```text
src/test/java/com/codesn/
├── checks/ # Automated checks (BookingApiIT, etc.)
├── requests/ # API request classes (BookingApi, AuthApi, BaseApi)
├── payloads/ # POJO models for request/response bodies
└── utils/ # Utility classes (WaitForService, ApiLogger)
```


## Getting Started

### Running All Checks

```bash
mvn clean verify
```


### Running a Specific Check

```bash
mvn verify -Dit.test=BookingApiIT#postBookingReturns201
```


### Example Check

```java
@Test
public void postBookingReturns201() {
    BookingDates dates = new BookingDates(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 3));
    Booking payload = new Booking("Joe", "Twig", "joe@mm.com", "555-44-33", 80, true, dates, "Breakfast");

    Response response = BookingApi.postBooking(payload);

    assertEquals(201, response.getStatusCode());
}
```


### Adding a New Check

- Create a new method in the appropriate Api class under requests/
- Add any required POJOs in payloads/
- Write the check in the corresponding *IT class under checks/

