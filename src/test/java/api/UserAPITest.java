package api;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * UserAPITest validates the public User resource endpoints exposed by
 * https://reqres.in — a freely available REST API built for testing.
 *
 * <p>Test coverage:
 * <ul>
 *   <li>TC_API_001 – GET /users/{id} returns 200 with correct user data</li>
 *   <li>TC_API_002 – GET /users?page=2 returns paginated list</li>
 *   <li>TC_API_003 – POST /users creates a new user</li>
 *   <li>TC_API_004 – PUT /users/{id} updates a user</li>
 *   <li>TC_API_005 – DELETE /users/{id} returns 204</li>
 *   <li>TC_API_006 – GET /users/{id} for unknown id returns 404</li>
 *   <li>TC_API_007 – Data-driven: multiple valid user IDs</li>
 * </ul>
 */
public class UserAPITest {

    private static final Logger log = LoggerFactory.getLogger(UserAPITest.class);

    private APIClient apiClient;

    @BeforeClass(alwaysRun = true)
    public void classSetUp() {
        // reqres.in base URI; overriding the default so tests are self-contained
        apiClient = new APIClient("https://reqres.in/api");
        log.info("UserAPITest class setup complete.");
    }

    // -------------------------------------------------------------------------
    // TC_API_001 – Get single user
    // -------------------------------------------------------------------------

    @Test(
        testName    = "TC_API_001",
        description = "GET /users/2 should return HTTP 200 with correct user fields",
        priority    = 1,
        groups      = {"smoke", "api"}
    )
    public void getUser_validId_shouldReturn200WithUserData() {
        Response response = apiClient.get("/users/2");

        response.then()
            .statusCode(200)
            .body("data.id",         equalTo(2))
            .body("data.email",      containsString("@reqres.in"))
            .body("data.first_name", notNullValue())
            .body("data.last_name",  notNullValue())
            .body("data.avatar",     startsWith("https://"));

        log.info("TC_API_001 passed. User email: {}", response.jsonPath().getString("data.email"));

        // Additional explicit assertions with TestNG for richer failure messages
        Assert.assertEquals(response.getStatusCode(), 200,
            "Expected HTTP 200 for GET /users/2");
        Assert.assertNotNull(response.jsonPath().getString("data.email"),
            "User email should not be null");
    }

    // -------------------------------------------------------------------------
    // TC_API_002 – Get paginated user list
    // -------------------------------------------------------------------------

    @Test(
        testName    = "TC_API_002",
        description = "GET /users?page=2 should return a list of users on page 2",
        priority    = 2,
        groups      = {"api"}
    )
    public void getUsers_page2_shouldReturnPaginatedList() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 2);

        Response response = apiClient.get("/users", params);

        response.then()
            .statusCode(200)
            .body("page",          equalTo(2))
            .body("data",          notNullValue())
            .body("data.size()",   greaterThan(0))
            .body("per_page",      notNullValue())
            .body("total",         notNullValue())
            .body("total_pages",   notNullValue());

        int userCount = response.jsonPath().getList("data").size();
        Assert.assertTrue(userCount > 0,
            "Page 2 should contain at least one user. Found: " + userCount);
        log.info("TC_API_002 passed. Users on page 2: {}", userCount);
    }

    // -------------------------------------------------------------------------
    // TC_API_003 – Create user
    // -------------------------------------------------------------------------

    @Test(
        testName    = "TC_API_003",
        description = "POST /users should create a new user and return 201",
        priority    = 3,
        groups      = {"api"}
    )
    public void createUser_validPayload_shouldReturn201() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("job",  "QA Engineer");

        Response response = apiClient.post("/users", requestBody);

        response.then()
            .statusCode(201)
            .body("name",       equalTo("John Doe"))
            .body("job",        equalTo("QA Engineer"))
            .body("id",         notNullValue())
            .body("createdAt",  notNullValue());

        String createdId = response.jsonPath().getString("id");
        Assert.assertNotNull(createdId, "Created user should have a non-null ID");
        log.info("TC_API_003 passed. Created user ID: {}", createdId);
    }

    // -------------------------------------------------------------------------
    // TC_API_004 – Update user (PUT)
    // -------------------------------------------------------------------------

    @Test(
        testName    = "TC_API_004",
        description = "PUT /users/2 should update user job title and return 200",
        priority    = 4,
        groups      = {"api"}
    )
    public void updateUser_validPayload_shouldReturn200() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Jane Doe");
        requestBody.put("job",  "Senior SDET");

        Response response = apiClient.put("/users/2", requestBody);

        response.then()
            .statusCode(200)
            .body("name",       equalTo("Jane Doe"))
            .body("job",        equalTo("Senior SDET"))
            .body("updatedAt",  notNullValue());

        log.info("TC_API_004 passed. UpdatedAt: {}",
            response.jsonPath().getString("updatedAt"));
    }

    // -------------------------------------------------------------------------
    // TC_API_005 – Delete user
    // -------------------------------------------------------------------------

    @Test(
        testName    = "TC_API_005",
        description = "DELETE /users/2 should return HTTP 204 No Content",
        priority    = 5,
        groups      = {"api"}
    )
    public void deleteUser_validId_shouldReturn204() {
        Response response = apiClient.delete("/users/2");

        Assert.assertEquals(response.getStatusCode(), 204,
            "Expected HTTP 204 No Content for DELETE /users/2");
        Assert.assertTrue(response.getBody().asString().isEmpty(),
            "Response body should be empty for 204 No Content");

        log.info("TC_API_005 passed. DELETE returned 204.");
    }

    // -------------------------------------------------------------------------
    // TC_API_006 – Not found
    // -------------------------------------------------------------------------

    @Test(
        testName    = "TC_API_006",
        description = "GET /users/9999 should return HTTP 404",
        priority    = 6,
        groups      = {"api"}
    )
    public void getUser_unknownId_shouldReturn404() {
        Response response = apiClient.get("/users/9999");

        Assert.assertEquals(response.getStatusCode(), 404,
            "Expected HTTP 404 for unknown user ID 9999");

        log.info("TC_API_006 passed. 404 correctly returned for unknown user.");
    }

    // -------------------------------------------------------------------------
    // TC_API_007 – Data-driven: multiple valid user IDs
    // -------------------------------------------------------------------------

    @Test(
        testName     = "TC_API_007",
        description  = "Data-driven: GET /users/{id} should return 200 for multiple valid IDs",
        priority     = 7,
        groups       = {"api"},
        dataProvider = "validUserIds"
    )
    public void getUser_multipleValidIds_shouldAllReturn200(int userId) {
        Response response = apiClient.get("/users/" + userId);

        Assert.assertEquals(response.getStatusCode(), 200,
            "Expected 200 for user ID: " + userId);
        Assert.assertEquals(response.jsonPath().getInt("data.id"), userId,
            "Returned user ID should match requested ID.");

        log.info("TC_API_007 passed for userId={}.", userId);
    }

    @DataProvider(name = "validUserIds")
    public Object[][] validUserIdsProvider() {
        return new Object[][] {
            { 1 }, { 2 }, { 3 }, { 4 }, { 5 }, { 6 }
        };
    }
}
