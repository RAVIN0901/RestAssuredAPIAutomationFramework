package test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.codoid.products.exception.FilloException;
import com.codoid.products.fillo.Connection;
import com.codoid.products.fillo.Fillo;
import com.codoid.products.fillo.Recordset;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import BaseUtility.FileNameConstant;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import listener.RestAssuredListener;
import pojos.Booking;
import pojos.BookingDates;

public class DataDrivenTestingUsingExcelFile {
	@Test(dataProvider="ExcelTestData")
	public void DataDrivenTesting(Map<String,String> testData) throws JsonProcessingException {
		System.out.println(testData.get("Firstname"));
		int totalprice=Integer.parseInt(testData.get("TotalPrice"));
		BookingDates bookingDates = new BookingDates("2023-03-25", "2023-03-30");
		Booking booking = new Booking(testData.get("FirstName"), testData.get("LastName"), "breakfast", totalprice, true, bookingDates);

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
     @DataProvider(name="ExcelTestData")
	public Object[][] getTestData() throws FilloException{
		String query="select * from sheet1  where Run='Yes'";
		Object[][]objArray=null;
		Map<String,String> testData=null;
		List<Map<String,String>> testDataList=null;
		Fillo fillo=new Fillo();
		Connection connection=null;
		Recordset recordset=null;
		connection=fillo.getConnection(FileNameConstant.EXCEL_TEST_DATA);
		recordset=connection.executeQuery(query);
		
		testDataList=new ArrayList<Map<String,String>>();
		
		while(recordset.next()) {
			testData=new TreeMap<String,String>(String.CASE_INSENSITIVE_ORDER);
		  for(String field:recordset.getFieldNames()) {
			  testData.put(field, recordset.getField(field));
		  }
		  testDataList.add(testData);
		}
		objArray=new Object[testDataList.size()][1];
		for(int i=0;i<testDataList.size();i++) {
			objArray[i][0]=testDataList.get(i);
		}
		return objArray;
	}
	
}
