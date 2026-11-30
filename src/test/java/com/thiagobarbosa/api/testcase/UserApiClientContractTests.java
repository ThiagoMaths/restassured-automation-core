package com.thiagobarbosa.api.testcase;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.thiagobarbosa.api.models.User;
import com.thiagobarbosa.api.services.UserApiClient;
import io.restassured.builder.RequestSpecBuilder;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

/** Exercises the real HTTP client against a local stub, not a live provider. */
public class UserApiClientContractTests {
    private HttpServer server;
    private UserApiClient client;
    private final AtomicReference<String> method = new AtomicReference<>();
    private final AtomicReference<String> path = new AtomicReference<>();
    private final AtomicReference<String> authorization = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private int responseStatus;
    private String responseBody;

    @BeforeMethod
    public void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/users", exchange -> {
            method.set(exchange.getRequestMethod());
            path.set(exchange.getRequestURI().getPath());
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(responseStatus, responseStatus == 204 ? -1 : body.length);
            if (responseStatus != 204) exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        client = new UserApiClient(new RequestSpecBuilder()
                .setBaseUri("http://127.0.0.1")
                .setPort(server.getAddress().getPort())
                .setContentType("application/json")
                .addHeader("Authorization", "Bearer local-test-only")
                .build());
    }

    @AfterMethod(alwaysRun = true)
    public void stopServer() {
        if (server != null) server.stop(0);
    }

    @Test
    public void shouldSerializeCreateRequestAndValidateResponseSchema() throws Exception {
        responseStatus = 201;
        responseBody = validUser();
        client.createUser(new User("Example User", "user@example.test", "female", "active"))
                .then().statusCode(201).body(matchesJsonSchemaInClasspath("schemas/user.schema.json"));
        assertRequest("POST", "/users");
        JsonNode body = new ObjectMapper().readTree(requestBody.get());
        Assert.assertEquals(body.get("email").asText(), "user@example.test");
        Assert.assertEquals(body.get("name").asText(), "Example User");
    }

    @Test
    public void shouldReadUserById() {
        responseStatus = 200;
        responseBody = validUser();
        client.getUser(7).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/user.schema.json"))
                .body("id", equalTo(7));
        assertRequest("GET", "/users/7");
    }

    @Test
    public void shouldSerializeUpdateRequest() throws Exception {
        responseStatus = 200;
        responseBody = validUser();
        client.updateUser(7, new User("Updated User", "user@example.test", "female", "inactive"))
                .then().statusCode(200);
        assertRequest("PUT", "/users/7");
        Assert.assertEquals(new ObjectMapper().readTree(requestBody.get()).get("status").asText(), "inactive");
    }

    @Test
    public void shouldAcceptDeleteWithoutResponseBody() {
        responseStatus = 204;
        responseBody = "";
        client.deleteUser(7).then().statusCode(204).body(equalTo(""));
        assertRequest("DELETE", "/users/7");
    }

    @Test
    public void shouldExposeNotFoundResponse() {
        responseStatus = 404;
        responseBody = "{\"message\":\"Resource not found\"}";
        client.getUser(7).then().statusCode(404).body("message", equalTo("Resource not found"));
        assertRequest("GET", "/users/7");
    }

    @Test
    public void shouldExposeUnauthorizedResponse() {
        responseStatus = 401;
        responseBody = "{\"message\":\"Authentication failed\"}";
        client.getUser(7).then().statusCode(401).body("message", equalTo("Authentication failed"));
    }

    @Test
    public void shouldExposeValidationErrors() {
        responseStatus = 422;
        responseBody = "[{\"field\":\"email\",\"message\":\"is invalid\"}]";
        client.createUser(new User("Example", "invalid", "female", "active"))
                .then().statusCode(422).body("[0].field", equalTo("email"));
        assertRequest("POST", "/users");
    }

    @Test(expectedExceptions = AssertionError.class)
    public void shouldRejectResponseWithoutRequiredSchemaFields() {
        responseStatus = 200;
        responseBody = "{\"id\":7}";
        client.getUser(7).then().body(matchesJsonSchemaInClasspath("schemas/user.schema.json"));
    }

    private void assertRequest(String expectedMethod, String expectedPath) {
        Assert.assertEquals(method.get(), expectedMethod);
        Assert.assertEquals(path.get(), expectedPath);
        Assert.assertEquals(authorization.get(), "Bearer local-test-only");
    }

    private String validUser() {
        return "{\"id\":7,\"name\":\"Example User\",\"email\":\"user@example.test\",\"gender\":\"female\",\"status\":\"active\"}";
    }
}
