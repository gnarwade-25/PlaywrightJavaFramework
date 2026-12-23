package pages;

import com.microsoft.playwright.Page;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingFormPage {
    Page page;
    private static final String  name_label = "Full Name";
    private static final String  eamil_label = "Email";


    public BookingFormPage(Page page){
        this.page=page;

    }

    public void FillandConfirm(String fullname,String email,String phone){
        page.getByLabel(name_label).fill(fullname);
        page.getByLabel(eamil_label).fill(email);
        page.locator("#phone").fill(phone);
        page.locator("#confirm-booking").click();
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
    }
}
