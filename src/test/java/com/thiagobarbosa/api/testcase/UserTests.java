package com.thiagobarbosa.api.testcase;

import com.thiagobarbosa.api.models.User;
import com.thiagobarbosa.api.services.UserApiClient;
import com.thiagobarbosa.api.utils.FakerUtil;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.*;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class UserTests {

    private UserApiClient userClient;
    private User testUser;
    private int userId;
    private Response response;


    @BeforeClass
    public void init() {
        userClient = new UserApiClient();
    }

    @BeforeMethod
    public void setup() {
        userId = 0;
        testUser = FakerUtil.generateUsers();
        Response response = userClient.createUser(testUser);
        response.then().statusCode(201);
        userId = response.jsonPath().getInt("id");
        Assert.assertTrue(userId > 0, "Created user must have a positive ID");
        response.then().body(matchesJsonSchemaInClasspath("schemas/user.schema.json"));
    }

    @Test
    public void shouldReadUserSuccessfully() {
         response =  userClient.getUser(userId);

        Assert.assertEquals(response.statusCode(), 200);
        response.then().body(matchesJsonSchemaInClasspath("schemas/user.schema.json"));
        Assert.assertEquals(response.jsonPath().getString("email"), testUser.getEmail());

    }

    @Test
    public void shouldUpdateUserSuccessfully() {
        User updateUser = FakerUtil.generateUsers();

        response = userClient.updateUser(userId, updateUser);
        Assert.assertEquals(response.statusCode(), 200);
        response.then().body(matchesJsonSchemaInClasspath("schemas/user.schema.json"));
        Assert.assertEquals(response.jsonPath().getString("name"), updateUser.getName());
    }

    @Test
    public void shouldDeleteUserSuccessfully() {

        userClient.deleteUser(userId)
                .then()
                .statusCode(204);

        userClient.getUser(userId)
                .then()
                .statusCode(404);

        userId = 0;

    }

    @AfterMethod(alwaysRun = true)
    public void teardown() {
        if (userId > 0){
            int cleanupStatus = userClient.deleteUser(userId).statusCode();
            Assert.assertTrue(cleanupStatus == 204 || cleanupStatus == 404,
                    "Cleanup must delete the user or confirm it is already absent; HTTP " + cleanupStatus);
            userId = 0;
        }
    }


}

