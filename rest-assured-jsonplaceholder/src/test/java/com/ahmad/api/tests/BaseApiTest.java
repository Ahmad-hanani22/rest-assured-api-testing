package com.ahmad.api.tests;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;

public class BaseApiTest {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
        System.out.println("Base URI set to: " + RestAssured.baseURI);
    }
}
