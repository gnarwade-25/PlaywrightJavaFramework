package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import tests.TestBase;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPage extends TestBase {
Page page;
String base_url;

 private static final String email_placeholder ="you@email.com";
 private static final String password_label= "Password";
    public LoginPage(Page page, String baseUrl) {
        this.page =page;
        this.base_url= baseUrl;
    }

    public DashboardPage loginToApplication(){
        page.navigate(base_url);
        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");

        //locators
        page.getByPlaceholder(email_placeholder).fill("ganeshnarwade007@gmail.com");
        page.getByLabel(password_label).fill("Autoplay@2026");
        page.waitForNavigation(new Page.WaitForNavigationOptions().setUrl("**/"), () ->
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click());
        DashboardPage dashboardPage =new DashboardPage(page);
        return dashboardPage;
    }
}
