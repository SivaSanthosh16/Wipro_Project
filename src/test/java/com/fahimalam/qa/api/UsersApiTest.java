package com.fahimalam.qa.api;

import com.fahimalam.qa.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Rest-Assured CRUD checks against the configurable ReqRes demo API. */
public class UsersApiTest {

    @Test(groups = "api")
    public void listUsersReturnsUserFieldsAndAcceptableResponseTime() {
        Response response = given()
                .spec(ApiConfig.requestSpecification())
                .when()
            .get(usesReqres() ? "/users?page=2" : "/users");
        if (usesReqres()) {
            response.then()
                .statusCode(200)
                .contentType(containsString("application/json"))
                .time(lessThan(10000L))
                .body("page", equalTo(2))
                .body("data", not(empty()))
                .body("data[0].id", greaterThan(0))
                .body("data[0].email", containsString("@"));
        } else {
            response.then()
                .statusCode(200)
                .contentType(containsString("application/json"))
                .time(lessThan(10000L))
                .body("size()", equalTo(10))
                .body("[0].id", equalTo(1))
                .body("[0].email", containsString("@"));
        }
    }

    @Test(groups = "api")
    public void getSingleUserReturnsExpectedFields() {
        Response response = given()
                .spec(ApiConfig.requestSpecification())
                .when()
            .get("/users/2");
        if (usesReqres()) {
            response.then()
                .statusCode(200)
                .body("data.id", equalTo(2))
                .body("data.email", containsString("@"))
                .body("data.first_name", not(emptyString()))
                .body("data.last_name", not(emptyString()));
        } else {
            response.then()
                .statusCode(200)
                .body("id", equalTo(2))
                .body("email", containsString("@"))
                .body("name", not(emptyString()))
                .body("company.name", not(emptyString()));
        }
    }

    @Test(groups = "api")
    public void createUserReturnsCreatedPayload() {
        String payload = """
                { "name": "Automation User", "job": "QA Engineer" }
                """;

        Response response = given()
                .spec(ApiConfig.requestSpecification())
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
            .post("/users");
        if (usesReqres()) {
            response.then()
                .statusCode(201)
                .body("name", equalTo("Automation User"))
                .body("job", equalTo("QA Engineer"))
                .body("id", not(emptyOrNullString()))
                .body("createdAt", not(emptyOrNullString()));
        } else {
            response.then()
                .statusCode(201)
                .body("name", equalTo("Automation User"))
                .body("job", equalTo("QA Engineer"))
                .body("id", greaterThan(0));
        }
    }

    @Test(groups = "api")
    public void updateUserReturnsUpdatedPayload() {
        Response response = given()
                .spec(ApiConfig.requestSpecification())
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Automation User\",\"job\":\"Senior QA\"}")
                .when()
            .put("/users/2");
        response.then()
            .statusCode(200)
            .body("name", equalTo("Automation User"))
            .body("job", equalTo("Senior QA"));
        if (usesReqres()) {
            response.then().body("updatedAt", not(emptyOrNullString()));
        }
    }

    @Test(groups = "api")
    public void deleteUserReturnsNoContent() {
        Response response = given()
                .spec(ApiConfig.requestSpecification())
                .when()
            .delete("/users/2");
        response.then().statusCode(usesReqres() ? 204 : 200);
        }

        private boolean usesReqres() {
        return "reqres".equalsIgnoreCase(Config.get("api.provider", "jsonplaceholder"));
    }
}
