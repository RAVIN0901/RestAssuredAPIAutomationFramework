package test;

import org.hamcrest.Matchers;
import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import BaseUtility.BaseTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class PostApiRequest extends BaseTest{
	@Test
	public void createBooking() {
        JSONObject bookingDates = new JSONObject();
        bookingDates.put("checkin", "2025-01-01");
        bookingDates.put("checkout", "2025-01-10");

     
        JSONObject requestBody = new JSONObject();
        requestBody.put("firstname", "John");
        requestBody.put("lastname", "Doe");
        requestBody.put("totalprice", 150);
        requestBody.put("depositpaid", true);
        requestBody.put("bookingdates", bookingDates);
        requestBody.put("additionalneeds", "Breakfast");

		
        // Send POST request
        Response response = RestAssured
                .given()
                .baseUri("https://restful-booker.herokuapp.com")
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                .when()
                    .post("/booking")
                .then()
                .assertThat()
                    .statusCode(200)
                    .body("booking.firstname",Matchers.equalTo("John"))
                    .body("booking.lastname",Matchers.equalTo("Doe"))
                    .body("booking.totalprice",Matchers.equalTo(150))
                    .body("booking.additionalneeds",Matchers.equalTo("Breakfast"))
                    .extract().response();
        System.out.println("Response Body:");
        System.out.println(response.asPrettyString());
         
        int bookingId=response.path("bookingid");
        RestAssured
        .given()
        .contentType(ContentType.JSON)
        .pathParam("bookingID", bookingId)
        .baseUri("https://restful-booker.herokuapp.com/booking")
        .when()
        .get("{bookingID}")
        .then()
        .assertThat()
        .statusCode(200);
        
        
	}

}
