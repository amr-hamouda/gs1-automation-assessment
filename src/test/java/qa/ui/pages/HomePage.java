package qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import qa.support.TestData;

public final class HomePage extends Page {
    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(TestData.required("ui.baseUrl"));
        return this;
    }

    public UploadPage fileUpload() {
        click(By.linkText("File Upload"));
        return new UploadPage(driver);
    }

    public DynamicLoadingPage dynamicLoading() {
        click(By.linkText("Dynamic Loading"));
        return new DynamicLoadingPage(driver);
    }
}
