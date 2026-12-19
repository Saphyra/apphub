package com.github.saphyra.apphub.integration.backend.calendar.share.label;

import com.github.saphyra.apphub.integration.action.backend.IndexPageActions;
import com.github.saphyra.apphub.integration.action.backend.calendar.CalendarEventActions;
import com.github.saphyra.apphub.integration.action.backend.calendar.CalendarLabelActions;
import com.github.saphyra.apphub.integration.action.backend.calendar.CalendarShareActions;
import com.github.saphyra.apphub.integration.action.backend.calendar.EventRequestFactory;
import com.github.saphyra.apphub.integration.core.BackEndTest;
import com.github.saphyra.apphub.integration.framework.ResponseValidator;
import com.github.saphyra.apphub.integration.framework.db.dynamodb.UserDynamoDbRepository;
import com.github.saphyra.apphub.integration.structure.api.calendar.EventRequest;
import com.github.saphyra.apphub.integration.structure.api.calendar.EventResponse;
import com.github.saphyra.apphub.integration.structure.api.calendar.Grant;
import com.github.saphyra.apphub.integration.structure.api.calendar.RepetitionType;
import com.github.saphyra.apphub.integration.structure.api.calendar.ShareObjectRequest;
import com.github.saphyra.apphub.integration.structure.api.calendar.SharedObjectType;
import com.github.saphyra.apphub.integration.structure.api.user.RegistrationParameters;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class DeleteLabelTest extends BackEndTest {
    private static final String LABEL = "label";

    /**
     * Tests deleting a shared calendar label.
     *
     * <ul>
     *   <li>validate that a user with DELETE and VIEW grants can delete the label, which is removed from both owner and shared views</li>
     * </ul>
     */
    @Test(groups = {"be", "calendar"})
    public void deleteLabel() {
        RegistrationParameters ownerData = RegistrationParameters.validParameters();
        String ownerToken = IndexPageActions.registerAndLogin(getServerPort(), ownerData);
        UUID ownerId = UserDynamoDbRepository.getUserIdByEmail(ownerData.getEmail());

        RegistrationParameters sharedWithData = RegistrationParameters.validParameters();
        String sharedWithToken = IndexPageActions.registerAndLogin(getServerPort(), sharedWithData);
        UUID sharedWithUserId = UserDynamoDbRepository.getUserIdByEmail(sharedWithData.getEmail());

        //Create label
        UUID labelId = CalendarLabelActions.createLabel(getServerPort(), ownerToken, LABEL)
            .getLabelId();

        //Share label
        ShareObjectRequest shareLabelRequest = ShareObjectRequest.builder()
            .sharedWith(sharedWithUserId)
            .owner(ownerId)
            .objectId(labelId)
            .parent(ownerId)
            .type(SharedObjectType.LABEL)
            .grants(Set.of(Grant.DELETE, Grant.VIEW))
            .build();
        CalendarShareActions.shareObject(getServerPort(), ownerToken, shareLabelRequest);

        //Delete label
        CalendarLabelActions.deleteLabel(getServerPort(), sharedWithToken, labelId);

        //Verify label is deleted
        assertThat(CalendarLabelActions.getLabels(getServerPort(), sharedWithToken)).isEmpty();
        assertThat(CalendarLabelActions.getLabels(getServerPort(), ownerToken)).isEmpty();
    }

    /**
     * Tests deletion of a shared calendar label without DELETE grant.
     *
     * <ul>
     *   <li>validate that a user lacking DELETE grant receives 404 when attempting to delete the label</li>
     * </ul>
     */
    @Test(groups = {"be", "calendar"})
    public void deleteLabel_noGrant() {
        RegistrationParameters ownerData = RegistrationParameters.validParameters();
        String ownerToken = IndexPageActions.registerAndLogin(getServerPort(), ownerData);
        UUID ownerId = UserDynamoDbRepository.getUserIdByEmail(ownerData.getEmail());

        RegistrationParameters sharedWithData = RegistrationParameters.validParameters();
        String sharedWithToken = IndexPageActions.registerAndLogin(getServerPort(), sharedWithData);
        UUID sharedWithUserId = UserDynamoDbRepository.getUserIdByEmail(sharedWithData.getEmail());

        //Create label
        UUID labelId = CalendarLabelActions.createLabel(getServerPort(), ownerToken, LABEL)
            .getLabelId();

        //Share label
        ShareObjectRequest shareLabelRequest = ShareObjectRequest.builder()
            .sharedWith(sharedWithUserId)
            .owner(ownerId)
            .objectId(labelId)
            .parent(ownerId)
            .type(SharedObjectType.LABEL)
            .grants(Set.of(Grant.VIEW))
            .build();
        CalendarShareActions.shareObject(getServerPort(), ownerToken, shareLabelRequest);

        //Delete label
        ResponseValidator.verifyNotFound(CalendarLabelActions.getDeleteLabelResponse(getServerPort(), sharedWithToken, labelId));

        //Verify label is deleted
        assertThat(CalendarLabelActions.getLabels(getServerPort(), sharedWithToken)).hasSize(1);
        assertThat(CalendarLabelActions.getLabels(getServerPort(), ownerToken)).hasSize(1);
    }


    /**
     * Tests deletion of a shared label when the label is associated with an event of a user the label is shared with.
     */
    @Test(groups = {"be", "calendar"})
    public void deleteSharedLabelOfEvent() {
        RegistrationParameters ownerData = RegistrationParameters.validParameters();
        String ownerToken = IndexPageActions.registerAndLogin(getServerPort(), ownerData);
        UUID ownerId = UserDynamoDbRepository.getUserIdByEmail(ownerData.getEmail());

        RegistrationParameters sharedWithData = RegistrationParameters.validParameters();
        String sharedWithToken = IndexPageActions.registerAndLogin(getServerPort(), sharedWithData);
        UUID sharedWithUserId = UserDynamoDbRepository.getUserIdByEmail(sharedWithData.getEmail());

        //Create label
        UUID labelId = CalendarLabelActions.createLabel(getServerPort(), ownerToken, LABEL)
            .getLabelId();

        //Share label
        ShareObjectRequest shareLabelRequest = ShareObjectRequest.builder()
            .sharedWith(sharedWithUserId)
            .owner(ownerId)
            .objectId(labelId)
            .parent(ownerId)
            .type(SharedObjectType.LABEL)
            .grants(Set.of(Grant.VIEW))
            .build();
        CalendarShareActions.shareObject(getServerPort(), ownerToken, shareLabelRequest);

        //Create event
        EventRequest createEventRequest = EventRequestFactory.validRequest(RepetitionType.ONE_TIME)
            .toBuilder()
            .labels(Map.of(labelId, ownerId))
            .build();

        UUID eventId = CalendarEventActions.createEvent(getServerPort(), sharedWithToken, createEventRequest);

        //Delete label
        CalendarLabelActions.deleteLabel(getServerPort(), ownerToken, labelId);

        //Verify event is visible only for sharedWith
        List<EventResponse> ownerEvents = CalendarEventActions.getEvents(getServerPort(), ownerToken);
        assertThat(ownerEvents).isEmpty();
        List<EventResponse> events = CalendarEventActions.getEvents(getServerPort(), sharedWithToken);
        assertThat(events).extracting(EventResponse::getTitle).containsExactly(createEventRequest.getTitle());

        //Verify label is not assigned to event anymore
        assertThat(events.getFirst().getLabels()).isEmpty();
    }
}
