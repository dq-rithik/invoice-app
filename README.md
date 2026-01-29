# Invoice Application

A Spring Boot-based fintech invoice management system with real-time notifications.

## Features

- **Invoice Management**: Create and manage invoices with line items, tax, and discounts.
- **Real-time Notifications**:
    - **SMS**: Integration with Twilio for sending SMS notifications to customers upon invoice creation.
    - **WebSocket**: Real-time updates to store owners.
- **Data Persistence**: Uses MySQL for reliable data storage.

## Technologies

- Java 21
- Spring Boot 3.2.2
- Spring Data JPA
- Spring WebSocket
- MySQL
- Twilio SDK

## Configuration

The application requires the following configuration in `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/fintech_db
spring.datasource.username=root
spring.datasource.password=root

# Twilio Configuration
twilio.account-sid=YOUR_TWILIO_SID
twilio.auth-token=YOUR_TWILIO_AUTH_TOKEN
twilio.phone-number=YOUR_TWILIO_PHONE_NUMBER
twilio.default-country-code=+91
```

## Running the Application

1.  Ensure MySQL is running and the database `fintech_db` exists.
2.  Run the application using Maven:
    ```bash
    mvn spring-boot:run
    ```

## API Usage

### Create Invoice
**POST** `/api/invoices`

```json
{
  "customerName": "John Doe",
  "customerPhone": "9876543210",
  "dueDate": "2023-12-31",
  "paymentType": "CASH",
  "items": [
    {
      "productName": "Service A",
      "quantity": 1,
      "price": 100.00
    }
  ]
}
```
