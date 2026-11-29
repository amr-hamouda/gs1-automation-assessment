package qa.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.LogConfig;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import qa.support.TestData;

final class BooksService {
    private static final String BOOKS = "/api/v1/Books";
    private final RequestSpecification settings;

    BooksService() {
        int timeout = TestData.integer("api.timeoutMs");
        var config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout)
                        .setParam("http.socket.timeout", timeout))
                .logConfig(LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails());
        settings = new RequestSpecBuilder()
                .setBaseUri(TestData.required("api.baseUrl"))
                .setAccept(ContentType.JSON)
                .setConfig(config)
                .build();
    }

    ValidatableResponse get(int id) {
        return request().pathParam("id", id).get(BOOKS + "/{id}").then();
    }

    ValidatableResponse create(String payload) {
        return request().contentType(ContentType.JSON).body(payload).post(BOOKS).then();
    }

    private RequestSpecification request() {
        RequestSpecification request = RestAssured.given().spec(settings);
        String proxyHost = System.getProperty("api.proxyHost");
        if (proxyHost != null && !proxyHost.isBlank()) {
            request.proxy(proxyHost, Integer.getInteger("api.proxyPort", 8080));
        }
        return request;
    }
}
