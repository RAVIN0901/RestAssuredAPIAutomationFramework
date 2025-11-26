package test;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;

import org.apache.commons.io.FileUtils;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;

import BaseUtility.FileNameConstant;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import listener.RestAssuredListener;
import net.minidev.json.JSONArray;
import pojos.Booking;
import pojos.BookingDates;

public class DataDrivenTestingUsingJsonFile {

	@Test(dataProvider="getTestdata")
	public void dataDrivenTestingUsingJson(LinkedHashMap<String,String> testData) throws JsonProcessingException {

		
		BookingDates bookingDates = new BookingDates("2023-03-25", "2023-03-30");
		Booking booking = new Booking(testData.get("firstname"), testData.get("lastname"), "breakfast", 1000, true, bookingDates);

		//serialization
		ObjectMapper objectMapper = new ObjectMapper();
		String requestBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(booking);
		System.out.println(requestBody);

		
		Response response =
		RestAssured
			.given()
			     .filter(new RestAssuredListener())
				.contentType(ContentType.JSON)
				.body(requestBody)
				.baseUri("https://restful-booker.herokuapp.com/booking")
			.when()
				.post()
			.then()
				.assertThat()
				.statusCode(200)
			.extract()
				.response();
	}
	@DataProvider(name="getTestdata")
	public Object[] getTestDataUsingjson() throws IOException {
		Object[] obj=null;
		String jsonTestdata=FileUtils.readFileToString(new File(FileNameConstant.JSON_TEST_DATA),"UTF-8");
		JSONArray jsonarray=JsonPath.read(jsonTestdata, "$");
		obj=new Object[jsonarray.size()];
		for(int i=0;i<jsonarray.size();i++) {
			obj[i]=jsonarray.get(i);
		}
		return obj;
	}
}
