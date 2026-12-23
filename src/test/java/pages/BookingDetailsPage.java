package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingDetailsPage {
    private final Page page;
    private final String bookingId;

    public BookingDetailsPage(Page page, String bookingId) {
        this.page = page;
        this.bookingId = bookingId;
        assertThat(page).hasURL(Pattern.compile(".*/bookings/" + bookingId + "$"));
        assertThat(page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Cancel Booking"))).isVisible();
    }

    public String getBookingId() {
        return bookingId;
    }

    public void cancelBooking() {
        page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Cancel Booking")).click();

        var cancelDialog = page.getByRole(AriaRole.DIALOG);
        assertThat(cancelDialog).isVisible();
        page.waitForNavigation(new Page.WaitForNavigationOptions().setUrl("**/bookings"), () ->
                cancelDialog.getByRole(AriaRole.BUTTON,
                        new Locator.GetByRoleOptions().setName("Yes, cancel it")).click());
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("My Bookings"))).isVisible();
    }
}
