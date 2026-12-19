package com.github.saphyra.apphub.integration.frontend.calendar.share.label;

import com.github.saphyra.apphub.integration.action.frontend.calendar.CalendarEventPageActions;
import com.github.saphyra.apphub.integration.action.frontend.calendar.CalendarFlow;
import com.github.saphyra.apphub.integration.action.frontend.calendar.CalendarIndexPageActions;
import com.github.saphyra.apphub.integration.action.frontend.calendar.CalendarLabelsPageActions;
import com.github.saphyra.apphub.integration.action.frontend.calendar.CalendarSharePageActions;
import com.github.saphyra.apphub.integration.action.frontend.calendar.CreateEventParameters;
import com.github.saphyra.apphub.integration.core.SeleniumTest;
import com.github.saphyra.apphub.integration.framework.AwaitilityWrapper;
import com.github.saphyra.apphub.integration.framework.Constants;
import com.github.saphyra.apphub.integration.framework.ToastMessageUtil;
import com.github.saphyra.apphub.integration.localization.LocalizedText;
import com.github.saphyra.apphub.integration.structure.api.calendar.Grant;
import com.github.saphyra.apphub.integration.structure.api.calendar.RepetitionType;
import com.github.saphyra.apphub.integration.structure.view.calendar.CalendarLabel;
import com.github.saphyra.apphub.integration.structure.view.calendar.CalendarOccurrence;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import java.util.List;

import static com.github.saphyra.apphub.integration.action.frontend.calendar.CreateEventParameters.DEFAULT_TITLE;
import static org.assertj.core.api.Assertions.assertThat;

public class CalendarDeleteSharedLabelTest extends SeleniumTest {
    private static final String LABEL_1 = "label-1";
    private static final String EVENT_TITLE = "event-title";

    /**
     * Deletes a shared label when owner has DELETE grant.
     *
     * <ul>
     *   <li>Owner shares label with DELETE grant.</li>
     *   <li>Shared user deletes the label.</li>
     *   <li>Verify label removed from both users and event remains.</li>
     * </ul>
     */
    @Test(groups = {"fe", "calendar"})
    void deleteSharedLabel() {
        CalendarFlow.TestContext testContext = CalendarFlow.initContext(getServerPort(), extractDrivers(2));
        WebDriver ownerDriver = testContext.ownerDriver();
        WebDriver sharedWithDriver = testContext.sharedWithDriver();

        //Create event with label
        CreateEventParameters parameters = CalendarFlow.createEvent(ownerDriver, List.of(LABEL_1), null);

        //Share label
        shareLabel(ownerDriver, testContext.sharedWithUserData().getEmail(), false);

        //Delete label
        CalendarIndexPageActions.toLabelsPage(sharedWithDriver);

        CalendarLabelsPageActions.getLabel(sharedWithDriver, LABEL_1 + Constants.SHARED_SUFFIX)
            .delete(sharedWithDriver)
            .confirmDeletion(sharedWithDriver);

        //Verify label is deleted
        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarLabelsPageActions.getLabels(sharedWithDriver)).isEmpty());

        CalendarSharePageActions.back(ownerDriver);
        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarLabelsPageActions.getLabels(ownerDriver)).isEmpty());
        CalendarLabelsPageActions.back(ownerDriver);

        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarIndexPageActions.getLabels(ownerDriver)).isEmpty());
        AwaitilityWrapper.retry(() -> CalendarIndexPageActions.setReferenceDate(ownerDriver, parameters.getStartDate()));
        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarIndexPageActions.getOccurrencesOnDate(ownerDriver, parameters.getStartDate())).hasSize(1));
    }

    /**
     * Attempts to delete a shared label without DELETE grant.
     *
     * <ul>
     *   <li>Owner shares label without DELETE grant.</li>
     *   <li>Shared user attempts deletion.</li>
     *   <li>Verify label remains visible for both users.</li>
     * </ul>
     */
    @Test(groups = {"fe", "calendar"})
    public void deleteSharedLabel_noGrant() {
        CalendarFlow.TestContext testContext = CalendarFlow.initContext(getServerPort(), extractDrivers(2));
        WebDriver ownerDriver = testContext.ownerDriver();
        WebDriver sharedWithDriver = testContext.sharedWithDriver();

        //Create event with label
        CalendarFlow.createEvent(ownerDriver, List.of(LABEL_1), null);

        //Share label
        shareLabel(ownerDriver, testContext.sharedWithUserData().getEmail(), true);

        //Delete label
        CalendarIndexPageActions.toLabelsPage(sharedWithDriver);

        CalendarLabelsPageActions.getLabel(sharedWithDriver, LABEL_1 + Constants.SHARED_SUFFIX)
            .delete(sharedWithDriver)
            .confirmDeletion(sharedWithDriver);

        //Verify label is not deleted
        CalendarSharePageActions.back(ownerDriver);
        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarLabelsPageActions.getLabels(ownerDriver)).extracting(CalendarLabel::getLabel).containsExactly(LABEL_1));

        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarLabelsPageActions.getLabels(sharedWithDriver)).extracting(CalendarLabel::getLabel).containsExactly(LABEL_1 + Constants.SHARED_SUFFIX));
    }

    /**
     * Tests deletion of a shared label when the label is associated with an event of a user the label is shared with.
     */
    @Test(groups = {"fe", "calendar"})
    public void deleteSharedLabelOfEvent() {
        CalendarFlow.TestContext testContext = CalendarFlow.initContext(getServerPort(), extractDrivers(2));
        WebDriver ownerDriver = testContext.ownerDriver();
        WebDriver sharedWithDriver = testContext.sharedWithDriver();

        //Create event with label
        CalendarFlow.createEvent(ownerDriver, List.of(LABEL_1), null);

        //Share label
        shareLabel(ownerDriver, testContext.sharedWithUserData().getEmail(), true);

        //Create event with shared label
        CalendarIndexPageActions.openCreateEventPage(sharedWithDriver);
        CreateEventParameters parameters = CreateEventParameters.valid(RepetitionType.ONE_TIME)
            .toBuilder()
            .existingLabels(List.of(LABEL_1 + Constants.SHARED_SUFFIX))
            .title(EVENT_TITLE)
            .build();
        CalendarEventPageActions.fillForm(sharedWithDriver, parameters);
        CalendarEventPageActions.create(sharedWithDriver);
        ToastMessageUtil.verifySuccessToast(sharedWithDriver, LocalizedText.CALENDAR_EVENT_CREATED);

        //Delete shared label
        CalendarLabelsPageActions.back(ownerDriver);
        AwaitilityWrapper.getWithWait(() -> CalendarLabelsPageActions.getLabel(ownerDriver, LABEL_1))
            .orElseThrow()
            .delete(ownerDriver)
            .confirmDeletion(ownerDriver);

        //Verify event visibility
        CalendarLabelsPageActions.back(ownerDriver);
        CalendarIndexPageActions.setReferenceDate(ownerDriver, parameters.getStartDate());
        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarIndexPageActions.getOccurrencesOnDate(ownerDriver, parameters.getStartDate()))
            .hasSize(1)
            .first()
            .extracting(CalendarOccurrence::getTitle)
            .isEqualTo(DEFAULT_TITLE)
        );

        CalendarIndexPageActions.setReferenceDate(sharedWithDriver, parameters.getStartDate());
        AwaitilityWrapper.awaitAssert(() -> assertThat(CalendarIndexPageActions.getOccurrencesOnDate(sharedWithDriver, parameters.getStartDate()))
            .hasSize(1)
            .first()
            .extracting(CalendarOccurrence::getTitle)
            .isEqualTo(EVENT_TITLE));
    }

    private void shareLabel(WebDriver ownerDriver, String sharedWithEmail, boolean removeDeleteGrant) {
        CalendarFlow.shareLabel(ownerDriver, sharedWithEmail, driver -> {
            CalendarSharePageActions.selectAllGrants(driver);
            if (removeDeleteGrant) {
                CalendarSharePageActions.toggleGrant(driver, Grant.DELETE);
            }
        });
    }
}
