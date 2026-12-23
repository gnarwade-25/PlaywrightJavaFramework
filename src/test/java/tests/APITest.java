package tests;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;

public class APITest {

    @Test
    public void e2eApiTest(){
        HashMap<Object,Object> loginPayload = new HashMap<>();
        loginPayload.put("email","ganeshnarwade007@gmail.com");
        loginPayload.put("password","Autoplay@2026");

        Playwright playwright =Playwright.create();
       APIRequestContext apiRequest= playwright.request().newContext();
       APIResponse loginResponse = apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(loginPayload));
       Assert.assertTrue(loginResponse.ok());
       System.out.println(loginResponse.text());

        String token = JsonPath.read(loginResponse.text(),"$.token");
        System.out.println("Login success "+ token);

        //Create event
        String eventTitle ="Playwright API Event";
        HashMap<Object,Object> createEventPayload = new HashMap<>();
        createEventPayload.put("title",eventTitle);
        createEventPayload.put("description","API testing");
        createEventPayload.put("category","Workshop");
        createEventPayload.put("venue","workstation");
        createEventPayload.put("city","Pune");
        createEventPayload.put("eventDate","2027-01-08T08:24:00.000Z");
        createEventPayload.put("price",120);
        createEventPayload.put("totalSeats",50);

        APIResponse eventResponse = apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization","Bearer "+token).setData(createEventPayload));

        System.out.println("Status Code: " + eventResponse.status());
        System.out.println("Status Text: " + eventResponse.statusText());
        System.out.println("Response Body: " + eventResponse.text());
        System.out.println("Is API successful: " + eventResponse.ok());
        Assert.assertTrue(eventResponse.ok(),"Create event API successful");
       int eventId = JsonPath.read(eventResponse.text(),"$.data.id");
       System.out.println("Event created and its Id is "+eventId);

       //Get Event
        APIResponse retrieveEvents = apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events?page=1&limit=12",
                RequestOptions.create().setQueryParam("page","1").setQueryParam("limit","12")
                        .setHeader("Authorization","Bearer "+token));
       Assert.assertTrue(retrieveEvents.ok(), " Event retrieval is successful");

       List<Integer> allEventIds = JsonPath.read(retrieveEvents.text(),"$.data[*].id");
       Assert.assertTrue(allEventIds.contains(eventId),"Create event should appear in event list");


       //Delete Events
        APIResponse deleteResponse = apiRequest.delete("https://api.eventhub.rahulshettyacademy.com/api/events/"+eventId,
                RequestOptions.create().setHeader("Authorization","Bearer "+token));
        Assert.assertTrue(deleteResponse.ok(),"deleted successfully");

        //Verify deletion is success> and event does not exist anymore

        APIResponse verifyRes = apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events?page=1&limit=12",
                RequestOptions.create()
                        .setQueryParam("page", "1")
                        .setQueryParam("limit", "12")
                        .setHeader("Authorization", "Bearer " + token));

        Assert.assertTrue(verifyRes.ok(), "Post delete event list should succeed");

// Extract IDs from response body
        List<Integer> idsAftDeletion =JsonPath.read(verifyRes.text(), "$.data[*].id");

// Verify deleted event is not present
        Assert.assertFalse(idsAftDeletion.contains(eventId),
                "Deleted event must no longer appear in list");

        System.out.println("Deletion Verified: event no longer in list.");






    }
}
