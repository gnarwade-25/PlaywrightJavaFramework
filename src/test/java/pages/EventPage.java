package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EventPage {
    Page page;

    public EventPage(Page page){
        this.page=page;
    }

    public void goTo(){
        page.locator("#nav-events").click();
    }
    public Locator waitForEventsToLoad(){

        Locator eventCards= page.getByTestId("event-card");
        assertThat(eventCards.first()).isVisible();
        return eventCards;
    }

    public Locator findEventCards(String titleCard) {

        Locator eventCards = waitForEventsToLoad();

        Locator targetCard = eventCards.filter(
                new Locator.FilterOptions().setHasText(titleCard));

        System.out.println("Searching for event: " + titleCard);
        System.out.println("Total event cards: " + eventCards.count());

        assertThat(targetCard).isVisible();

        return targetCard;
    }
    public BookingFormPage proceedToBookingEvent(Locator targetCard){

        targetCard.getByTestId("book-now-btn").click();
        return new BookingFormPage(page);
    }

    public int getSeatCount(Locator targetCard){
        //assertThat(targetCard).isVisible();
        String seatsText = targetCard.getByText("seats").innerText();
        System.out.println(seatsText);
        return Integer.parseInt(seatsText.split(" ")[0]);

    }

}
