# Instructions for candidates

This is the Java version of the Payment Gateway challenge. If you haven't already read this [README.md](https://github.com/cko-recruitment/) on the details of this exercise, please do so now.

## Requirements
- JDK 17
- Docker

## Template structure

src/ - A skeleton SpringBoot Application

test/ - Some simple JUnit tests

imposters/ - contains the bank simulator configuration. Don't change this

.editorconfig - don't change this. It ensures a consistent set of rules for submissions when reformatting code

docker-compose.yml - configures the bank simulator


## API Documentation
For documentation openAPI is included, and it can be found under the following url: **http://localhost:8090/swagger-ui/index.html**

**Feel free to change the structure of the solution, use a different library etc.**


## Building and Running

1.  **Start the Bank Simulator:**
    The project includes a `docker-compose.yml` file to run a bank simulator.

    ```bash
    docker-compose up -d
    ```

2.  **Run the Application:**
    The application can be run using the included Gradle wrapper.

    ```bash
    ./gradlew bootRun
    ```

    The server will start on `http://localhost:8090`.


## Endpoints

The primary API endpoints are:

-   `POST /payment`: Submits a payment for processing.
-   `GET /payment/{id}`: Retrieves the details of a specific payment by its UUID.

## Running Tests

The project uses JUnit 5 for testing. To run the test suite, execute the following command:

```bash
./gradlew test
```

## Key assumptions during the implementation:

- The amount is constrained to be greater than zero.
- Invalid input data for payment processing is still stored with "Rejected" status.
- CVV is not getting stored along with payment details and only used to transfer payment data to the 
bank simulator.
- When the response body of the bank simulator is null currently it is treated as declined response,
which might need further clarification.
