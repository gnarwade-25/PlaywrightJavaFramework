package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicsTest {
    Playwright playwright;
    Browser browser;
    Page page ;

    @BeforeMethod(alwaysRun = true)
    public void setUp(){

     playwright = Playwright.create();
     browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
     page = browser.newPage();
     page.navigate("https://eventhub.rahulshettyacademy.com/login");
     PlaywrightAssertions.setDefaultAssertionTimeout(7000);//global assertion timeout 7 sec
     page.setDefaultTimeout(5000);
    }

    @Test(description = "Create Event-Book that event and verify if its booked")
    public void DemoTest() {


        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");

        //locators
        page.getByPlaceholder("you@email.com").fill("ganeshnarwade007@gmail.com");
        page.getByLabel("Password").fill("Autoplay@2026");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
       assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

       //create event from event page
       page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
       page.locator("#event-title-input").fill("QA Summit Pune");
       page.locator("#admin-event-form textarea").fill("QA summit for Pune engineers");
       page.getByLabel("Category").selectOption("Concert");
       page.getByLabel("City").fill("Test City");
       page.getByLabel("Venue").fill("Test phase 3");
       page.getByLabel("Event Date & Time").fill("2026-12-29T13:42");
       page.getByLabel("Price ($)").fill("100");
       page.getByLabel("Total Seats").fill("200");
       page.locator("#add-event-btn").click();

       //Event created
      assertThat(page.getByText("Event Created!")).isVisible();

      //Steps2- Verify event created
        page.locator("#nav-events").click();
       Locator eventCards= page.getByTestId("event-card");
       System.out.println(eventCards.count());

       //visibility of event we have added
       Locator targetCard= eventCards.filter(new Locator.FilterOptions().setHasText("QA Summit Pune"));
        assertThat(targetCard).isVisible();
        String seatsText = targetCard.getByText("seats").innerText();
        int seatsNumBeforeBooking = Integer.parseInt(seatsText.split(" ")[0]);
        System.out.println(seatsText);
        targetCard.getByTestId("book-now-btn").click();

        //Steps 3- Book the event with details
        page.getByLabel("Full Name").fill("Test User");
        page.getByLabel("Email").fill("TestUser@gmail.com");
        page.locator("#phone").fill("0987654321");
        page.locator("#confirm-booking").click();
        //confirm bookings
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
        String bookingRef= page.locator(".booking-ref").innerText();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("View My Bookings")).click();

        //verify booking history
        Locator bookingCards= page.getByTestId("booking-card");//{loc1,loc2,loc3}
        System.out.println(bookingCards.count());
        Locator targetBookingCards= bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
        assertThat(targetBookingCards).isVisible();

     //seat count reduction check
        page.locator("#nav-events").click();
        page.waitForTimeout(1000);
        Locator eventCardsAfterBooking= page.getByTestId("event-card");
        //visibility of event we have added
        Locator targetCardAfterBooking= eventCardsAfterBooking.filter(new Locator.FilterOptions().setHasText("QA Summit Pune"));
        String seatsTextAfterBooking = targetCardAfterBooking.getByText("seats").innerText();
        System.out.println(seatsTextAfterBooking);
        //AfterBooking < BeforeBooking
        //197 seats available

       int seatsNumAfterBooking = Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
        Assert.assertTrue(seatsNumBeforeBooking > seatsNumAfterBooking);

    }

    @AfterMethod
    public void tearDown(){

    }
}
