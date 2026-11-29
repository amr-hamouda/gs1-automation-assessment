package qa.api;

import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.testng.annotations.Test;
import qa.support.TestData;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.testng.Assert.assertEquals;

public final class BooksApiTest {
    private final BooksService books = new BooksService();

    @Test(groups = "api")
    public void retrievesAnExistingBookWithTheRequestedId() {
        int id = TestData.integer("api.existingBookId");

        books.get(id)
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", is(id))
                .body("title", matchesPattern("(?sU).*\\S.*"))
                .body("pageCount", greaterThan(0));
    }

    @Test(groups = "api")
    public void echoesSubmittedBookFieldsWhenCreatingABook() {
        String payload = TestData.textResource(TestData.required("api.createPayload"));
        JsonPath expected = JsonPath.from(payload);

        String returnedDate = books.create(payload)
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", is(expected.getInt("id")))
                .body("title", is(expected.getString("title")))
                .body("pageCount", is(expected.getInt("pageCount")))
                .body("description", is(expected.getString("description")))
                .body("excerpt", is(expected.getString("excerpt")))
                .body("publishDate", matchesPattern("(?sU).*\\S.*"))
                .extract().path("publishDate");

        assertEquals(asUtcInstant(returnedDate), asUtcInstant(expected.getString("publishDate")),
                "Publication date in the echoed mock record");
    }

    @Test(groups = "api")
    public void returnsNotFoundForAnUnseededBookId() {
        int id = TestData.integer("api.missingBookId");

        books.get(id).statusCode(404);
    }

    private static Instant asUtcInstant(String value) {
        try {
            return java.time.OffsetDateTime.parse(value).toInstant();
        } catch (java.time.format.DateTimeParseException e) {
            // A date without an offset in this mock is interpreted as UTC.
            return LocalDateTime.parse(value).toInstant(ZoneOffset.UTC);
        }
    }
}
