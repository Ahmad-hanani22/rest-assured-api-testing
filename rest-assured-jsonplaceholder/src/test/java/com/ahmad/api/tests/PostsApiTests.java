package com.ahmad.api.tests;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class PostsApiTests extends BaseApiTest {

    private static int createdPostId;
    
    @Test
    public void testGetAllPosts() {
        given()
            .log().all()
            .when()
            .get("/posts")
            .then()
            .log().all()
            .statusCode(200)
            .body("size()", greaterThan(0))
            .body("[0].id", notNullValue())
            .body("[0].userId", notNullValue());
    }

    @Test
    public void testGetSinglePostById() {
        int postId = 1;

        given()
            .log().all()
        .when()
            .get("/posts/{id}", postId)
        .then()
            .log().all()
            .statusCode(200)
            .body("id", equalTo(postId))
            .body("userId", notNullValue())
            .body("title", not(isEmptyOrNullString()));
    }

    @Test
    public void testCreatePost() {
        String requestBody = """
                {
                    "title": "My Test Post from Rest Assured",
                    "body": "This is the content of my automated test post.",
                    "userId": 1
                }
                """;

        Response response =
            given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(requestBody)
            .when()
                .post("/posts")
            .then()
                .log().all()
                .statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("My Test Post from Rest Assured"))
                .body("userId", equalTo(1))
                .extract()
                .response();

        createdPostId = response.path("id");
        System.out.println("Created post with id = " + createdPostId);
    }

    @Test(dependsOnMethods = "testCreatePost")
    public void testUpdatePost() {
        String updatedBody = """
                {
                    "id": 1,
                    "title": "Updated Title from Rest Assured",
                    "body": "Updated content after automation test.",
                    "userId": 1
                }
                """;

        given()
            .log().all()
            .contentType(ContentType.JSON)
            .body(updatedBody)
        .when()
            .put("/posts/{id}", 1)
        .then()
            .log().all()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("title", equalTo("Updated Title from Rest Assured"))
            .body("body", equalTo("Updated content after automation test."))
            .body("userId", equalTo(1));

        System.out.println("Updated post with static id=1");
    }


    @Test(dependsOnMethods = "testUpdatePost")
    public void testDeletePost() {
        given()
            .log().all()
        .when()
            .delete("/posts/{id}", createdPostId)
        .then()
            .log().all()
            .statusCode(200);
        System.out.println("Deleted post with id = " + createdPostId);
    }

    @Test(dependsOnMethods = "testDeletePost")
    public void testGetDeletedPost() {
        given()
            .log().all()
        .when()
            .get("/posts/{id}", createdPostId)
        .then()
            .log().all()
            .statusCode(404);  
    }

}
