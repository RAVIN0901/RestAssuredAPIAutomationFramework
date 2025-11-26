package test;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.json.simple.JSONArray;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.jayway.jsonpath.JsonPath;

import BaseUtility.FileNameConstant;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class PostAPIRequestUsingFile {
	@Test
	public void postAPIRequest() throws IOException {
		String postAPIRequestBody=FileUtils.readFileToString(new File(FileNameConstant.POST_API_REQUEST_BODY),"UTF-8");
		System.out.println(postAPIRequestBody);
		Response response=
		 RestAssured
		.given()
		.contentType(ContentType.JSON)
		.body(postAPIRequestBody)
		.baseUri("https://restful-booker.herokuapp.com/booking")
		.when()
		.post()
		.then()
		.assertThat()
		.statusCode(200)
		.extract()
		.response();
String firstname = JsonPath.read(response.asString(), "$.booking.firstname");
Assert.assertEquals(firstname, "John");

	}
}
