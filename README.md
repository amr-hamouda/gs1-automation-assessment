# GS1 UI and API automation

Five independent TestNG scenarios in one Maven project. The UI tests drive the public [The Internet](https://the-internet.herokuapp.com/) demo in Chrome. The API tests call the Books endpoints documented by [FakeRESTApi](https://fakerestapi.azurewebsites.net/swagger/index.html).

## Run

After extracting the ZIP, enter the `gs1-automation` directory (the one containing `pom.xml`). Use JDK 17 or later, Maven 3.9+, and Chrome or Chromium. Verify that `mvn -version` points to the expected JDK. On the first run Maven needs access to Maven Central. Selenium Manager can resolve the driver for a normal Chrome installation; if automatic download is blocked, install matching ChromeDriver and pass its path.

```sh
mvn clean test                  # all five tests
mvn test -Dgroups=ui           # Selenium only
mvn test -Dgroups=api          # REST Assured only
mvn test -Dgroups=ui -Dui.headless=false
```

For a custom installed browser: `mvn clean test -Dui.chromeBinary="/path/to/chrome" -Dwebdriver.chrome.driver="/path/to/chromedriver"`. Behind an HTTP proxy, set `-Dui.proxy=http://host:port -Dapi.proxyHost=host -Dapi.proxyPort=port`; configure Maven's download proxy separately in Maven settings. Trust your organization's CA through the standard browser/JDK trust stores if required. Surefire XML and text reports are under `target/surefire-reports/`.

## Coverage

| Test | What it verifies |
| --- | --- |
| File Upload | Navigates from the home page, selects the bundled PNG, submits, then checks the confirmation and exact uploaded filename. |
| Dynamic Loading Example 2 | Navigates from the home page, starts Example 2, and uses explicit waits for the rendered greeting and hidden loading element. Asserts `Hello World!`. |
| GET an existing book | Checks HTTP 200, JSON, the requested ID, a nonblank title, and positive page count. |
| POST a synthetic book | Checks HTTP 200 and the echoed submitted fields, including the publication date. |
| GET a missing book | Sends a valid integer ID outside the sample dataset and requires HTTP 404. |

## Design and data

- `qa.ui.pages` owns locators, transitions, and explicit waits. UI tests own assertions and use a fresh Chrome session per test.
- `qa.api.BooksService` owns the Books paths and request options; API tests own status and body assertions.
- `src/test/resources/test.properties` holds targets, fixture names, IDs, and expectations. Override a value with a same-name JVM property, for example `-Dapi.baseUrl=https://example.test`. The PNG and synthetic JSON request live in the same resources tree.
- FakeRESTApi may simulate writes without persisting them. The create test is only a response check; no later test assumes that it created a record. The positive and negative read tests use separate test data and can run in any order.
