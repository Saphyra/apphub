package com.github.saphyra.apphub.integration.frontend.notebook;

import com.github.saphyra.apphub.integration.action.frontend.index.IndexPageActions;
import com.github.saphyra.apphub.integration.action.frontend.modules.ModulesPageActions;
import com.github.saphyra.apphub.integration.action.frontend.notebook.NotebookActions;
import com.github.saphyra.apphub.integration.action.frontend.notebook.NotebookUtils;
import com.github.saphyra.apphub.integration.action.frontend.notebook.PinActions;
import com.github.saphyra.apphub.integration.action.frontend.notebook.PinGroupManagerActions;
import com.github.saphyra.apphub.integration.core.SeleniumTest;
import com.github.saphyra.apphub.integration.core.driver.WebDriverMode;
import com.github.saphyra.apphub.integration.framework.AwaitilityWrapper;
import com.github.saphyra.apphub.integration.framework.Constants;
import com.github.saphyra.apphub.integration.framework.Navigation;
import com.github.saphyra.apphub.integration.framework.SleepUtil;
import com.github.saphyra.apphub.integration.framework.ToastMessageUtil;
import com.github.saphyra.apphub.integration.framework.WebElementUtils;
import com.github.saphyra.apphub.integration.localization.LocalizedText;
import com.github.saphyra.apphub.integration.structure.api.modules.ModuleLocation;
import com.github.saphyra.apphub.integration.structure.api.user.RegistrationParameters;
import com.github.saphyra.apphub.integration.structure.view.notebook.pin.PinGroup;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class PinGroupTest extends SeleniumTest {
    private static final String LIST_ITEM_TITLE_1 = "list-item-title-1";
    private static final String PIN_GROUP_NAME = "pin-group-name";
    private static final String NEW_PIN_GROUP_NAME = "new-pin-group-name";
    private static final String LIST_ITEM_TITLE_2 = "list-item-title-2";

    /**
     * Tests pin group creation, renaming, item addition/removal, and deletion.
     *
     * <ul>
     *   <li>Creates two list items and pins them.</li>
     *   <li>Attempts to create a blank and too‑long pin group name and verifies error messages.</li>
     *   <li>Creates a valid pin group, renames it (blank/too long tests), adds an item via drag & drop, removes the item, and deletes the group.</li>
     *   <li>Verifies that the default pin group remains open after operations.</li>
     * </ul>
     */
    @Test(groups = {"fe", "notebook", "headed-only"})
    void openParentOfPinnedItem() {
        WebDriver driver = extractDriver(WebDriverMode.HEADED);
        Navigation.toIndexPage(getServerPort(), driver);
        RegistrationParameters userData = RegistrationParameters.validParameters();
        IndexPageActions.registerUser(driver, userData);

        ModulesPageActions.openModule(getServerPort(), driver, ModuleLocation.NOTEBOOK);

        NotebookUtils.newOnlyTitle(getServerPort(), driver, LIST_ITEM_TITLE_1);
        NotebookUtils.newOnlyTitle(getServerPort(), driver, LIST_ITEM_TITLE_2);
        NotebookActions.findListItemByTitleValidated(driver, LIST_ITEM_TITLE_1)
            .pin(driver);
        NotebookActions.findListItemByTitleValidated(driver, LIST_ITEM_TITLE_2)
            .pin(driver);

        //Create - blank name
        PinActions.openPinGroupManager(driver);

        PinGroupManagerActions.createPinGroupWithName(driver, " ");

        ToastMessageUtil.verifyErrorToast(driver, LocalizedText.NOTEBOOK_PIN_GROUP_NAME_BLANK);

        //Create - too long name
        PinGroupManagerActions.createPinGroupWithName(driver, Stream.generate(() -> "a").limit(31).collect(Collectors.joining()));

        ToastMessageUtil.verifyErrorToast(driver, LocalizedText.NOTEBOOK_PIN_GROUP_NAME_TOO_LONG);

        //Create
        PinGroupManagerActions.createPinGroupWithName(driver, PIN_GROUP_NAME);

        AwaitilityWrapper.createDefault()
            .until(() -> PinGroupManagerActions.findPinGroupByName(driver, PIN_GROUP_NAME).isPresent())
            .assertTrue("PinGroup did not appear in PinGroupManager");

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.findPinGroupByName(driver, PIN_GROUP_NAME).isPresent())
            .assertTrue("PinGroup did not appear in PinGroup list");

        //Rename - blank name
        PinGroupManagerActions.findPinGroupByNameValidated(driver, PIN_GROUP_NAME)
            .openRenameDialog(driver);

        PinGroupManagerActions.renamePinGroup(driver, " ");

        ToastMessageUtil.verifyErrorToast(driver, LocalizedText.NOTEBOOK_PIN_GROUP_NAME_BLANK);

        //Rename too long name
        PinGroupManagerActions.renamePinGroup(driver, Stream.generate(() -> "a").limit(31).collect(Collectors.joining()));

        ToastMessageUtil.verifyErrorToast(driver, LocalizedText.NOTEBOOK_PIN_GROUP_NAME_TOO_LONG);

        //Rename
        PinGroupManagerActions.renamePinGroup(driver, NEW_PIN_GROUP_NAME);

        AwaitilityWrapper.createDefault()
            .until(() -> PinGroupManagerActions.findPinGroupByName(driver, NEW_PIN_GROUP_NAME).isPresent())
            .assertTrue("PinGroup did not appear in PinGroupManager");

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.findPinGroupByName(driver, NEW_PIN_GROUP_NAME).isPresent())
            .assertTrue("PinGroup did not appear in PinGroup list");

        //Add item to group
        PinGroupManagerActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME)
            .expand();

        WebElementUtils.dragAndDrop(
            driver,
            PinActions.findPinnedItemByTitle(driver, LIST_ITEM_TITLE_1).getWebElement(),
            PinActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME).getWebElement()
        );

        WebElementUtils.waitForSpinnerToDisappear(driver);

        PinActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME)
            .open(driver);

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.getPinnedItems(driver).size() == 1)
            .assertTrue("Content of active PinGroup is not updated.");

        AwaitilityWrapper.createDefault()
            .until(() -> !PinGroupManagerActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME).getItems().isEmpty())
            .assertTrue("Newly added list item did not appear in PinGroupManagerPinGroup items.");

        //Remove from group
        PinGroupManagerActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME)
            .getItems()
            .get(0)
            .remove();

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.getPinnedItems(driver).isEmpty())
            .assertTrue("Item is not removed from pinned items.");

        AwaitilityWrapper.createDefault()
            .until(() -> PinGroupManagerActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME).getItems().isEmpty())
            .assertTrue("Item is not removed from PinGroupManagerPinGroup items.");

        //Delete group
        PinGroupManagerActions.findPinGroupByNameValidated(driver, NEW_PIN_GROUP_NAME)
            .delete(driver);

        AwaitilityWrapper.createDefault()
            .until(() -> PinGroupManagerActions.getPinGroups(driver).isEmpty())
            .assertTrue("PinGroup is not removed from PinGroupManager");

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.getPinGroups(driver).stream().noneMatch(pinGroup -> pinGroup.getName().equals(NEW_PIN_GROUP_NAME)))
            .assertTrue("PinGroup is not removed from PinGroups");

        assertThat(PinActions.findPinGroupByNameValidated(driver, Constants.DEFAULT_PIN_GROUP_NAME).isOpened()).isTrue();

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.getPinnedItems(driver).size() == 2)
            .assertTrue("PinGroup items are not updated.");
    }

    /**
     * Tests ordering of pin groups after creation.
     *
     * <ul>
     *   <li>Creates two pin groups with a delay to ensure different timestamps.</li>
     *   <li>Verifies that the newly created group appears at the end.</li>
     *   <li>Opens the second group and checks that the order updates correctly.</li>
     * </ul>
     */
    @Test(groups = {"fe", "notebook"})
    public void orderPinGroups() {
        WebDriver driver = extractDriver();
        Navigation.toIndexPage(getServerPort(), driver);
        RegistrationParameters userData = RegistrationParameters.validParameters();
        IndexPageActions.registerUser(driver, userData);

        ModulesPageActions.openModule(getServerPort(), driver, ModuleLocation.NOTEBOOK);

        PinActions.openPinGroupManager(driver);

        PinGroupManagerActions.createPinGroupWithName(driver, PIN_GROUP_NAME);
        SleepUtil.sleep(2000);
        PinGroupManagerActions.createPinGroupWithName(driver, NEW_PIN_GROUP_NAME);

        AwaitilityWrapper.createDefault()
            .until(() -> PinActions.getPinGroups(driver).size() == 3)
            .assertTrue("PinGroups are not created.");

        AwaitilityWrapper.awaitAssert(() -> assertThat(PinActions.getPinGroups(driver)).extracting(PinGroup::getName).containsExactly(Constants.DEFAULT_PIN_GROUP_NAME, NEW_PIN_GROUP_NAME, PIN_GROUP_NAME));

        SleepUtil.sleep(1000);
        PinActions.findPinGroupByNameValidated(driver, PIN_GROUP_NAME)
            .open(driver);
        SleepUtil.sleep(2000);

        AwaitilityWrapper.awaitAssert(() -> assertThat(PinActions.getPinGroups(driver)).extracting(PinGroup::getName).containsExactly(Constants.DEFAULT_PIN_GROUP_NAME, PIN_GROUP_NAME, NEW_PIN_GROUP_NAME));
    }
}
