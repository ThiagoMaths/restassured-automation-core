package com.thiagobarbosa.api.services;

import com.thiagobarbosa.api.base.SpecsBuilder;
import com.thiagobarbosa.api.models.User;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Objects;

import static io.restassured.RestAssured.*;

public class UserApiClient {

    private static final String USER_ENDPOINT = "/users";
    private final RequestSpecification specification;

    public UserApiClient() {
        this(SpecsBuilder.authenticate());
    }

    public UserApiClient(RequestSpecification specification) {
        this.specification = Objects.requireNonNull(specification, "Request specification is required");
    }

    public Response createUser(User user) {
        return given()
                .spec(specification)
                .body(user)
                .when()
                .post(USER_ENDPOINT);
    }

    public Response getUser(int id) {
        return given()
                .spec(specification)
                .when()
                .get(USER_ENDPOINT + "/" + id);
    }

    public Response updateUser(int id, User user) {
        return given()
                .spec(specification)
                .body(user)
                .when()
                .put(USER_ENDPOINT + "/" + id);
    }

    public Response deleteUser(int id) {
        return given()
                .spec(specification)
                .when()
                .delete(USER_ENDPOINT + "/" + id);
    }

}
