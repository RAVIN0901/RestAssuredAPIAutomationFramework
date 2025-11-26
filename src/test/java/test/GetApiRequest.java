package test;

import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;

public class GetApiRequest {

    @Test
    public void getAllBookings() {

        RestAssured
            .given()
                .baseUri("https://restful-booker.herokuapp.com")
                .contentType(ContentType.JSON)
            .when()
                .get("/booking")
            .then()
                .assertThat()
                .statusCode(200)
                .statusLine("HTTP/1.1 200 OK")
                .log().all();
    }
}
