package com.demo.payment.gateway.controller;

import com.demo.payment.gateway.enums.PaymentStatus;
import com.demo.payment.gateway.model.PostPaymentRequest;
import com.demo.payment.gateway.model.PostPaymentResponse;
import java.util.UUID;
import io.restassured.RestAssured;
import org.apache.http.entity.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.http.HttpStatus;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ProblemDetail;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.utility.DockerImageName;

import static com.demo.payment.gateway.PaymentHelper.*;
import static com.demo.payment.gateway.PaymentHelper.verifyPostPaymentResponse;
import static com.demo.payment.gateway.exception.CommonExceptionHandler.ACQUIRING_BANK_SERVER_ERROR_EXCEPTION_MESSAGE;
import static com.demo.payment.gateway.exception.CommonExceptionHandler.EVENT_PROCESSING_EXCEPTION_MESSAGE;
import static com.demo.payment.gateway.exception.CommonExceptionHandler.IDEMPOTENCY_KEY_UNPROCESSABLE_CONTENT_EXCEPTION_MESSAGE;
import static com.demo.payment.gateway.utils.Constants.HEADER_IDEMPOTENCY_KEY;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentGatewayControllerIntegrationTest {

    private static final ComposeContainer acquiringBankSimulatorConfiguration =
        new ComposeContainer(
            DockerImageName.parse("docker:29.2.1"),
            new java.io.File("docker-compose.yml")
        );

    @LocalServerPort
    private Integer port;

    @BeforeAll
    static void beforeAll() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        acquiringBankSimulatorConfiguration.start();
    }

    @AfterAll
    static void afterAll() {
        acquiringBankSimulatorConfiguration.stop();
    }

    @BeforeEach
    void beforeEach() {
        RestAssured.baseURI = "http://localhost:" + port;
    }

    @Test
    void getPostPaymentEventById_shouldReturnPayment_whenPaymentExists() {
        var requestBody = buildAuthorizedPaymentRequest();
        var postPaymentResponse = postPaymentWithRandomIdempotencyKey(
            requestBody, HttpStatus.CREATED, PostPaymentResponse.class);
        var expectedResponse =
            getPayment(postPaymentResponse.id(), HttpStatus.OK, PostPaymentResponse.class);
        assertThat(expectedResponse).isNotNull();
        assertThat(expectedResponse.id()).isEqualTo(postPaymentResponse.id());
    }

    @Test
    void getPostPaymentEventById_ShouldReturnProblemDetails_whenPaymentDoesNotExist() {
        var problemDetailsResponse =
            getPayment(UUID.randomUUID(), HttpStatus.NOT_FOUND, ProblemDetail.class);
        assertThat(problemDetailsResponse).isNotNull();
        assertThat(problemDetailsResponse.getDetail())
            .isEqualTo(EVENT_PROCESSING_EXCEPTION_MESSAGE);
    }

    @Test
    void postPaymentEvent_shouldReturnPaymentWithAuthorizedStatus_whenBankIsAuthorized() {
        var requestBody = buildAuthorizedPaymentRequest();
        var postPaymentResponse = postPaymentWithRandomIdempotencyKey(
            requestBody, HttpStatus.CREATED, PostPaymentResponse.class);
        verifyPostPaymentResponse(postPaymentResponse, requestBody, PaymentStatus.AUTHORIZED);
    }

    @Test
    void postPaymentEvent_shouldReturnPaymentWithDeclinedStatus_whenBankIsUnauthorized() {
        var requestBody = buildUnauthorizedPaymentRequest();
        var postPaymentResponse = postPaymentWithRandomIdempotencyKey(
            requestBody, HttpStatus.CREATED, PostPaymentResponse.class);
        verifyPostPaymentResponse(postPaymentResponse, requestBody, PaymentStatus.DECLINED);
    }

    @Test
    void postPaymentEvent_shouldReturnBadRequestError_whenInvalidCardNumber() {
        var requestBody = buildInvalidCardNumberPaymentRequest();
        var problemDetailResponse = postPaymentWithRandomIdempotencyKey(
            requestBody, HttpStatus.BAD_REQUEST, ProblemDetail.class);
        assertThat(problemDetailResponse).isNotNull();
        assertThat(problemDetailResponse.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void postPaymentEvent_shouldReturnBadRequestError_whenCardExpired() {
        var requestBody = buildExpiredCardPaymentRequest();
        var problemDetailResponse = postPaymentWithRandomIdempotencyKey(
            requestBody, HttpStatus.BAD_REQUEST, ProblemDetail.class);
        assertThat(problemDetailResponse).isNotNull();
        assertThat(problemDetailResponse.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }


    @Test
    void postPaymentEvent_shouldReturnServiceUnavailableError_whenBankReturnsServiceUnavailableError() {
        var requestBody = buildServiceUnavailablePaymentRequest();
        var problemDetails = postPaymentWithRandomIdempotencyKey(
            requestBody, HttpStatus.SERVICE_UNAVAILABLE, ProblemDetail.class);
        assertThat(problemDetails).isNotNull();
        assertThat(problemDetails.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value());
        assertThat(problemDetails.getDetail())
            .isEqualTo(ACQUIRING_BANK_SERVER_ERROR_EXCEPTION_MESSAGE);
    }

    @Test
    void postPaymentEvent_shouldReturnTheSameResponse_whenIdempotencyKeyExistsWithTheSameInfo() {
        var idempotencyKey = UUID.randomUUID().toString();
        var requestBody = buildAuthorizedPaymentRequest();
        var firstResponse =
            postPayment(requestBody, HttpStatus.CREATED, PostPaymentResponse.class, idempotencyKey);

        var secondResponse = postPayment(
            requestBody, HttpStatus.ACCEPTED, PostPaymentResponse.class, idempotencyKey);

        assertThat(secondResponse).isNotNull();
        assertThat(secondResponse.id()).isEqualTo(firstResponse.id());
        assertThat(secondResponse.cardNumberLastFour())
            .isEqualTo(firstResponse.cardNumberLastFour());
    }

    @Test
    void postPaymentEvent_shouldReturnUnprocessableContentError_whenOneIdempotencyKeyForTwoRequests() {
        var idempotencyKey = UUID.randomUUID().toString();
        var requestBody = buildAuthorizedPaymentRequest();
        postPayment(requestBody, HttpStatus.CREATED, PostPaymentResponse.class, idempotencyKey);
        var secondRequestBody = buildUnauthorizedPaymentRequest();

        var problemDetails = postPayment(
            secondRequestBody, HttpStatus.UNPROCESSABLE_CONTENT, ProblemDetail.class, idempotencyKey);

        assertThat(problemDetails).isNotNull();
        assertThat(problemDetails.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT.value());
        assertThat(problemDetails.getDetail())
            .isEqualTo(IDEMPOTENCY_KEY_UNPROCESSABLE_CONTENT_EXCEPTION_MESSAGE);
    }

    private <T> T postPaymentWithRandomIdempotencyKey(PostPaymentRequest paymentRequest, HttpStatus expectedStatus,
        Class<T> responseType) {
        return postPayment(
            paymentRequest, expectedStatus, responseType, UUID.randomUUID().toString());
    }

    private <T> T postPayment(PostPaymentRequest paymentRequest, HttpStatus expectedStatus,
        Class<T> responseType, String idempotencyKey) {
        return given()
            .contentType(ContentType.APPLICATION_JSON.getMimeType())
            .header(HEADER_IDEMPOTENCY_KEY, idempotencyKey)
            .body(paymentRequest).log().all()
            .when()
                .post("/payment-gateway-api/payment")
            .then().log().all()
                .statusCode(expectedStatus.value())
            .extract()
                .as(responseType);
    }

    private <T> T getPayment(UUID paymentId, HttpStatus expectedStatus, Class<T> responseType) {
        return given()
            .when()
                .get("/payment-gateway-api/payment/" + paymentId)
            .then().log().all()
                .statusCode(expectedStatus.value())
            .extract()
                .as(responseType);
    }
}
