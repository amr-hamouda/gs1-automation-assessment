package qa.ui.pages;

import java.nio.file.Path;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class UploadPage extends Page {
    private static final By FILE = By.id("file-upload");
    private static final By SUBMIT = By.id("file-submit");

    UploadPage(WebDriver driver) {
        super(driver);
    }

    public UploadPage select(Path file) {
        visible(FILE).sendKeys(file.toAbsolutePath().toString());
        return this;
    }

    public UploadResult submit() {
        click(SUBMIT);
        return new UploadResult(driver);
    }

    public static final class UploadResult extends Page {
        private UploadResult(WebDriver driver) {
            super(driver);
        }

        public String heading() {
            return visible(By.cssSelector("#content h3")).getText();
        }

        public String uploadedFileName() {
            return visible(By.id("uploaded-files")).getText();
        }
    }
}
