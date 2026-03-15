package rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dk.cphbusiness.persistence.HibernateConfig;
import dk.cphbusiness.persistence.model.IJPAEntity;
import dk.cphbusiness.persistence.model.Person;
import dk.cphbusiness.rest.ApplicationConfig;
import dk.cphbusiness.rest.routes.RestRoutes;
import dk.cphbusiness.security.SecurityRoutes;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ResponseBody;
import jakarta.persistence.EntityManagerFactory;
import org.eclipse.jetty.http.HttpStatus;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.path;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.anyOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityTest {

    private static final String BASE_URL = "http://localhost:7777/api";

    private static ApplicationConfig appConfig;
    private static EntityManagerFactory emfTest;
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    private static String securityToken;
    private Map<String, IJPAEntity> populated;

    @BeforeAll
    static void setUpAll() {
        RestAssured.baseURI = BASE_URL;

        HibernateConfig.setTestMode(true);
        emfTest = HibernateConfig.getEntityManagerFactory();

        RestRoutes restRoutes = new RestRoutes();
        SecurityRoutes securityRoutes = new SecurityRoutes();
        appConfig = ApplicationConfig.getInstance()
                .security()
                .route(securityRoutes.getRouteResource("auth"))
                .route(securityRoutes.getRouteResource("protected"))
                .route(restRoutes.getRouteResource("open/person"))
                .route(restRoutes.getRouteResource("person"))
                .route(() -> path("/index", () -> get("/", ctx -> ctx.render("index.html"))))
                .cors()
                .exceptions()
                .apiExceptions();
        appConfig.start(7777);
    }

    @AfterAll
    static void afterAll() {
        HibernateConfig.setTestMode(false);
        HibernateConfig.shutdownTestEmf();
        if (appConfig != null) {
            appConfig.stopServer();
        }
    }

    @BeforeEach
    void setUpEach() {
        new TestUtils().createUsersAndRoles(emfTest);
        populated = new TestUtils().createPersonEntities(emfTest);
    }

    private static void login(String username, String password) {
        ObjectNode objectNode = JSON_MAPPER.createObjectNode()
                .put("username", username)
                .put("password", password);

        securityToken = given()
                .contentType(ContentType.JSON)
                .body(objectNode.toString())
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @Test
    @DisplayName("Test if server is up")
    void testServerIsUp() {
        given()
                .when()
                .get("/open/person")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Test login for user and access protected endpoint")
    void testRestForUser() {
        login("user", "user123");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + securityToken)
                .when()
                .get("/protected/user_demo")
                .then()
                .statusCode(200)
                .body("msg", equalTo("Hello from USER Protected"));
    }

    @Test
    @DisplayName("Test access ADMIN protected endpoint with USER role failing")
    void testRestForUserProtection() {
        login("user", "user123");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + securityToken)
                .when()
                .get("/protected/admin_demo")
                .then()
                .statusCode(403)
                .body(containsString("User was not authorized"));
    }

    @Test
    @DisplayName("Test verify endpoint")
    void testVerifyEndpoint() {
        login("user", "user123");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + securityToken)
                .when()
                .get("/auth/verify")
                .then()
                .statusCode(200)
                .body("msg", equalTo("Token is valid"));
    }

    @Test
    @DisplayName("Test CORS Headers")
    void testCorsHeaders() {
        String origin = "http://localhost:3000";

        given()
                .header("Origin", origin) // must be a value here to trigger CORS handling
                .when()
                .get("/open/person")
                .then()
                .header("Access-Control-Allow-Origin", anyOf(equalTo("*"), equalTo(origin)))
                .statusCode(200);
    }

    @Test
    @DisplayName("Test CORS Preflight against a protected route")
    void testCorsPreflight() {
        given()
                .header("Origin", "http://localhost:3000") // must be a value here to trigger CORS handling
                .header("Access-Control-Request-Method", "POST")
                .when()
                .options("/protected/admin_demo")
                .then()
                .header("Access-Control-Allow-Origin", "*")
                .statusCode(200);
    }

    @Test
    @DisplayName("Test Entities from DB")
    void testEntitiesFromDB() {
        login("admin", "admin123");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + securityToken)
                .when()
                .get("/person")
                .then()
                .statusCode(200)
                .body("size()", equalTo(3));
    }

    @Test
    @DisplayName("Test POST to Person Entities not allowed for User role")
    void testEntitiesFromDBNotAllowed() {
        login("user", "user123");

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + securityToken)
                .when()
                .post("/person")
                .then()
                .statusCode(403);
    }

    @Test
    @DisplayName("Test Log request details")
    void testLogRequest() {
        given()
                .log().all()
                .when()
                .get("/open/person")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Test Log response details")
    void testLogResponse() {
        given()
                .when()
                .get("/open/person")
                .then()
                .log().body()
                .statusCode(200);
    }

    @Test
    @DisplayName("Test getting person by id using some hamcrest matchers")
    void testGetById() {
        Person person = (Person) populated.get("Person1");

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/person/{id}", person.getId())
                .then()
                .statusCode(HttpStatus.OK_200)
                .body("id", equalTo(person.getId().intValue()))
                .body("firstName", equalTo(person.getFirstName()))
                .body("phones", hasItems(hasEntry("number", "12345678"), hasEntry("description", "Hans' telefon")));
    }

    @Test
    @DisplayName("Test getting a person by id that does not exist")
    void testError() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/person/{id}", 999999999)
                .then()
                .statusCode(HttpStatus.NOT_FOUND_404)
                .body("msg", equalTo("No person with that id"));
    }

    @Test
    @DisplayName("Test printing out the response body")
    void testPrintResponse() {
        Response response = given()
                .when()
                .get("/person/" + populated.get("Person1").getId());
        ResponseBody body = response.getBody();
        System.out.println(body.prettyPrint());

        response.then().body("lastName", equalTo("Hansen"));
    }

    @Test
    @DisplayName("Testing by extracting the response body as json with restassured JsonPath")
    void exampleJsonPathTest() {
        Response res = given().get("/person/" + populated.get("Person1").getId());
        assertEquals(200, res.getStatusCode());

        JsonPath jsonPath = new JsonPath(res.asString());
        assertEquals("hans@gmail.com", jsonPath.get("email"));
    }

    @Test
    @DisplayName("Test using some more hamcrest matchers, just for fun")
    void testNumeric() {
        assertThat(1.2, closeTo(1, 0.5));
        assertThat(5, greaterThanOrEqualTo(5));

        List<Integer> list = Arrays.asList(1, 2, 3);
        assertThat(list, everyItem(greaterThan(0)));
    }

    @Test
    @DisplayName("Test using some more hamcrest matchers, like IS, NOT etc")
    void testMoreReadable() {
        String str1 = "text";
        String str2 = "texts";
        String str3 = "texts";
        String str4 = "These are several texts in one sentence";

        assertThat(str1, not(str2));
        assertThat(str2, is(str3));
        assertThat(str4, containsString(str2));
    }
}
