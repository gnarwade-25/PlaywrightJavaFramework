package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import pages.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBuildTest extends TestBase{

    @Test(groups = {"smoke"}, description = "Create Event-Book that event and verify if its booked")
    public void DemoTest() {
        String eventTitle = "QA Summit Pune";
        String description ="QA summit for Pune engineers";

        LoginPage loginPage = new LoginPage(page, base_url);
       DashboardPage dashboardPage= loginPage.loginToApplication();
       dashboardPage.waitForEventsToLoad();
        AdminEventsPage adminEventsPage = new AdminEventsPage(page);
        adminEventsPage.goTo();
        adminEventsPage.createEvent(eventTitle,description,
                "concert","pune","ground","2026-12-30T13:42","50","200");

      //Steps2- Verify event created
        EventPage eventPage =new EventPage(page);
        eventPage.goTo();
       Locator targetCard= eventPage.findEventCards(eventTitle);
       int SeatNumberBeforeBooking= eventPage.getSeatCount(targetCard);
        BookingFormPage bookingFormPage = eventPage.proceedToBookingEvent(targetCard);
        bookingFormPage.FillandConfirm(
                "Test User","tets@booking.com","0987654321"
        );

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
