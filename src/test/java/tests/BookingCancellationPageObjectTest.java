package tests;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import pages.BookingDetailsPage;
import pages.DashboardPage;
import pages.LoginPage;
import pages.MyBookingsPage;

public class BookingCancellationPageObjectTest extends TestBase {

    @Test(groups = "smoke", description = "Cancel the first available booking and verify it is removed")
    public void cancelFirstAvailableBooking() {
        LoginPage loginPage = new LoginPage(page, base_url);
        DashboardPage dashboardPage = loginPage.loginToApplication();
        dashboardPage.waitForEventsToLoad();

        MyBookingsPage myBookingsPage = new MyBookingsPage(page);
        myBookingsPage.goTo();
        BookingDetailsPage bookingDetailsPage = myBookingsPage.viewFirstBooking();
        String bookingId = bookingDetailsPage.getBookingId();

        bookingDetailsPage.cancelBooking();
        myBookingsPage.assertBookingIsAbsent(bookingId);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
