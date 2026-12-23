package pages;

import com.microsoft.playwright.Page;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AdminEventsPage {

    Page page;
    //Locators
    private static final String category_label ="Category";
    private static final String city_label ="City";
    private static final String venue_label ="Venue";
    private static final String eventDateTime_label ="Event Date & Time";
    private static final String price_lable ="Price ($)";
    private static final String total_seats_label ="Total Seats";


    public AdminEventsPage(Page page) {
        this.page=page;

    }

    public void goTo() {

     page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");

    }
    public void createEvent(String eventTile,String description,String category,String city, String venue, String eventDate,String price,String totalseats){
        page.locator("#event-title-input").fill("QA Summit Pune");
        page.locator("#admin-event-form textarea").fill("QA summit for Pune engineers");
        page.getByLabel(category_label).selectOption("Concert");
        page.getByLabel(city_label).fill("Test City");
        page.getByLabel(venue_label).fill("Test phase 3");
        page.getByLabel(eventDateTime_label).fill("2026-12-30T13:42");
        page.getByLabel(price_lable).fill("100");
        page.getByLabel(total_seats_label).fill("200");
        page.locator("#add-event-btn").click();

        //Event created
        assertThat(page.getByText("Event Created!")).isVisible();
    }
}
