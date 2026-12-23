package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MockWebTest {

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

    @Test(description = "Sandbox banner is shown when 6 events returned")
    public void DemoTest() {


        //locators
        page.getByPlaceholder("you@email.com").fill("ganeshnarwade007@gmail.com");
        page.getByLabel("Password").fill("Autoplay@2026");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

        //create event from event page
        page.route("**/api/events**", route -> route.fulfill(new Route.FulfillOptions()
                .setPath(Paths.get("src/test/resources/event_6.json"))));

        page.navigate("https://eventhub.rahulshettyacademy.com/events");

        Locator eventCard = page.getByTestId("event-card");
        assertThat(eventCard.first()).isVisible();

        Assert.assertEquals(eventCard.count(), 6);
        assertThat(page.locator(".mx-1").first()).isVisible();

        page.route("**/api/events**", route -> route.fulfill(new Route.FulfillOptions()
                .setPath(Paths.get("src/test/resources/event_4.json"))));

        page.navigate("https://eventhub.rahulshettyacademy.com/events");

        Locator eventCard1 = page.getByTestId("event-card");
        assertThat(eventCard.first()).isVisible();

        Assert.assertEquals(eventCard1.count(), 4);
        assertThat(page.locator(".mx-1").first()).isHidden();
    }

        @Test
        public void routeResumeTest(){

            page.getByPlaceholder("you@email.com").fill("ganeshnarwade007@gmail.com");
            page.getByLabel("Password").fill("Autoplay@2026");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();


            //route.resume()
        page.getByTestId("nav-bookings").click();
        page.route("**api/bookings**",route -> route.resume(
                new Route.ResumeOptions().setUrl("https://eventhub.rahulshettyacademy.com/api/bookings/72116")
        ));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("view Details")).first().click();
        assertThat(page.getByText("Booking not found")).isVisible();// no booking yet//this should be access denied


    }
}
