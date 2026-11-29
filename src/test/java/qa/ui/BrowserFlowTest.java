package qa.ui;

import java.nio.file.Path;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import qa.support.TestData;
import qa.ui.pages.HomePage;

import static org.testng.Assert.assertEquals;

public final class BrowserFlowTest {
    private WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        if (Boolean.parseBoolean(TestData.required("ui.headless"))) {
            options.addArguments("--headless=new");
        }
        String chromeBinary = System.getProperty("ui.chromeBinary");
        if (chromeBinary != null && !chromeBinary.isBlank()) {
            options.setBinary(chromeBinary);
        }
        String proxy = System.getProperty("ui.proxy");
        if (proxy != null && !proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy);
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(TestData.integer("ui.pageLoadTimeoutSeconds")));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    @Test(groups = "ui")
    public void uploadsAnImageAndShowsItsExactFilename() {
        Path image = TestData.resourcePath(TestData.required("ui.uploadResource"));
        var result = new HomePage(driver).open().fileUpload().select(image).submit();

        assertEquals(result.heading(), TestData.required("ui.uploadHeading"), "Upload confirmation");
        assertEquals(result.uploadedFileName(), image.getFileName().toString(), "Uploaded file name");
    }

    @Test(groups = "ui")
    public void showsTheGreetingWhenExampleTwoCompletes() {
        String greeting = new HomePage(driver).open().dynamicLoading().exampleTwo().start().awaitResult();

        assertEquals(greeting, TestData.required("ui.dynamicGreeting"), "Rendered greeting");
    }
}
