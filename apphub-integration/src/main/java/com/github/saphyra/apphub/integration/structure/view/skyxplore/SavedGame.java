package com.github.saphyra.apphub.integration.structure.view.skyxplore;

import com.github.saphyra.apphub.integration.framework.WebElementUtils;
import lombok.Data;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

@Data
public class SavedGame {
    private final WebElement webElement;

    public List<GameSave> getSaves() {
        if (!isExpanded()) {
            webElement.click();
        }

        return webElement.findElements(By.className("skyxplore-game-save"))
            .stream()
            .map(GameSave::new)
            .toList();
    }

    private boolean isExpanded() {
        return WebElementUtils.getClasses(webElement)
            .contains("expanded");
    }

    public void delete(WebDriver driver) {
        webElement.findElement(By.className("skyxplore-delete-game-button"))
            .click();

        driver.findElement(By.id("skyxplore-delete-game-confirm-button"))
            .click();
    }
}
