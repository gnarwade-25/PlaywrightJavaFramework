package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MyBookingsPage {
    private final Page page;

    public MyBookingsPage(Page page) {
        this.page = page;
    }

    public void goTo() {
        page.waitForNavigation(new Page.WaitForNavigationOptions().setUrl("**/bookings"),
                () -> page.getByTestId("nav-bookings").click());
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("My Bookings"))).isVisible();
    }

    public BookingDetailsPage viewFirstBooking() {
        Locator firstBooking = page.getByTestId("booking-card").first();
        assertThat(firstBooking).isVisible();

        String bookingId = firstBooking.getByTestId("booking-id").innerText().replace("#", "").trim();
        page.waitForNavigation(new Page.WaitForNavigationOptions().setUrl("**/bookings/" + bookingId), () ->
                firstBooking.getByRole(AriaRole.LINK,
                        new Locator.GetByRoleOptions().setName("View Details")).click());

        return new BookingDetailsPage(page, bookingId);
    }

    public void assertBookingIsAbsent(String bookingId) {
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("My Bookings"))).isVisible();
        Locator matchingBookings = page.getByTestId("booking-card")
                .filter(new Locator.FilterOptions().setHasText("#" + bookingId));
        assertThat(matchingBookings).hasCount(0);
    }
}
