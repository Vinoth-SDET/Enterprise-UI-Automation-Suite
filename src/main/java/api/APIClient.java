package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.ConfigReader;

import java.util.Map;

/**
 * APIClient is a thin, reusable wrapper around REST Assured that
 * centralises base-URL configuration, default headers, logging, and
 * common HTTP operations.
 *
 * <pre>
 *   APIClient client = new APIClient();
 *   Response r = client.get("/users/2");
 *   r.then().statusCode(200);
 * </pre>
 */
public class APIClient {

    private static final Logger log = LoggerFactory.getLogger(APIClient.class);

    private final String baseUri;
    private final RequestSpecification baseSpec;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /**
     * Creates an APIClient using the {@code api.base.url} from config.
     */
    public APIClient() {
        this(ConfigReader.get("api.base.url"));
    }

    /**
     * Creates an APIClient with an explicit base URI.
     *
     * @param baseUri base URI (e.g. "https://reqres.in/api")
     */
    public APIClient(String baseUri) {
        this.baseUri = baseUri;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        this.baseSpec = buildBaseSpec();
        log.info("APIClient initialised with base URI: {}", baseUri);
    }

    // -------------------------------------------------------------------------
    // HTTP methods
    // -------------------------------------------------------------------------

    /**
     * Performs an HTTP GET request.
     *
     * @param endpoint path relative to the base URI (e.g. "/users/1")
     * @return REST Assured {@link Response}
     */
    public Response get(String endpoint) {
        log.info("GET {}{}", baseUri, endpoint);
        return baseSpec.when().get(endpoint);
    }

    /**
     * Performs an HTTP GET request with query parameters.
     *
     * @param endpoint    path relative to the base URI
     * @param queryParams key-value query parameters
     * @return REST Assured {@link Response}
     */
    public Response get(String endpoint, Map<String, Object> queryParams) {
        log.info("GET {}{} params={}", baseUri, endpoint, queryParams);
        return baseSpec.queryParams(queryParams).when().get(endpoint);
    }

    /**
     * Performs an HTTP POST request with a JSON body.
     *
     * @param endpoint path relative to the base URI
     * @param body     request body object (serialised to JSON by REST Assured)
     * @return REST Assured {@link Response}
     */
    public Response post(String endpoint, Object body) {
        log.info("POST {}{}", baseUri, endpoint);
        return baseSpec.body(body).when().post(endpoint);
    }

    /**
     * Performs an HTTP PUT request with a JSON body.
     *
     * @param endpoint path relative to the base URI
     * @param body     request body object
     * @return REST Assured {@link Response}
     */
    public Response put(String endpoint, Object body) {
        log.info("PUT {}{}", baseUri, endpoint);
        return baseSpec.body(body).when().put(endpoint);
    }

    /**
     * Performs an HTTP PATCH request with a JSON body.
     *
     * @param endpoint path relative to the base URI
     * @param body     request body object
     * @return REST Assured {@link Response}
     */
    public Response patch(String endpoint, Object body) {
        log.info("PATCH {}{}", baseUri, endpoint);
        return baseSpec.body(body).when().patch(endpoint);
    }

    /**
     * Performs an HTTP DELETE request.
     *
     * @param endpoint path relative to the base URI
     * @return REST Assured {@link Response}
     */
    public Response delete(String endpoint) {
        log.info("DELETE {}{}", baseUri, endpoint);
        return baseSpec.when().delete(endpoint);
    }

    // -------------------------------------------------------------------------
    // Builder / header helpers
    // -------------------------------------------------------------------------

    /**
     * Returns the base URI this client was configured with.
     */
    public String getBaseUri() {
        return baseUri;
    }

    /**
     * Returns a new RequestSpecification with an Authorization header set.
     *
     * @param token bearer token value (without "Bearer " prefix)
     * @return RequestSpecification with auth header
     */
    public RequestSpecification withBearerToken(String token) {
        return RestAssured.given()
            .spec(baseSpec)
            .header("Authorization", "Bearer " + token);
    }

    /**
     * Returns a new RequestSpecification with custom headers merged on top of
     * the defaults.
     *
     * @param headers additional headers
     * @return RequestSpecification with custom headers
     */
    public RequestSpecification withHeaders(Map<String, String> headers) {
        return RestAssured.given()
            .spec(baseSpec)
            .headers(headers);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private RequestSpecification buildBaseSpec() {
        return RestAssured.given()
            .baseUri(baseUri)
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .log().ifValidationFails();
    }
}
