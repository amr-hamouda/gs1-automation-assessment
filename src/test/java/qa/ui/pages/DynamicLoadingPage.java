package qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class DynamicLoadingPage extends Page {
    DynamicLoadingPage(WebDriver driver) {
        super(driver);
    }

    public Example exampleTwo() {
        click(By.cssSelector("a[href$='/dynamic_loading/2']"));
        return new Example(driver);
    }

    public static final class Example extends Page {
        private static final By LOADING = By.id("loading");
        private static final By RESULT = By.cssSelector("#finish h4");

        private Example(WebDriver driver) {
            super(driver);
        }

        public Example start() {
            click(By.cssSelector("#start button"));
            return this;
        }

        public String awaitResult() {
            String text = visible(RESULT).getText();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADING));
            return text;
        }
    }
}
