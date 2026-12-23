package tests;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.*;
import util.DataProviderUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBuildDataDrivenTest extends TestBase{
    @DataProvider(name = "eventBookingData")
    public Object[][] eventBookingData() throws IOException {
        return DataProviderUtil.getJsonDataToMap("/src/test/resources/EventBookingData.json");


    }


    @Test( groups = "smoke", dataProvider= "eventBookingData",description = "Create Event-Book that event and verify if its booked")
    public void DemoTest(HashMap<String, String> data) {


        LoginPage loginPage = new LoginPage(page, base_url);
       DashboardPage dashboardPage= loginPage.loginToApplication();
       dashboardPage.waitForEventsToLoad();
        AdminEventsPage adminEventsPage = new AdminEventsPage(page);
        adminEventsPage.goTo();
        adminEventsPage.createEvent(
                data.get("titlePrefix"),
                data.get("description"),
                data.get("concert"),
                data.get("city"),
                data.get("Venue"),
                data.get("datetime"),
                data.get("price"),
                data.get("totalseats"));

      //Steps2- Verify event created
        EventPage eventPage =new EventPage(page);
        eventPage.goTo();
       Locator targetCard= eventPage.findEventCards(data.get("titlePrefix"));
       int SeatNumberBeforeBooking= eventPage.getSeatCount(targetCard);
        BookingFormPage bookingFormPage = eventPage.proceedToBookingEvent(targetCard);
        bookingFormPage.FillandConfirm(data.get("fullname"),
                data.get("email"), data.get("phone"));


       //visibility of event we have added



        //Steps 3- Book the event with details

        //confirm bookings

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
        Assert.assertTrue(SeatNumberBeforeBooking > seatsNumAfterBooking);

    }

    @AfterMethod
    public void tearDown(){

    }
}
