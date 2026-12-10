package oeapi.testingweb;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * OEAPI v6 test components, test component offerings, their associations and
 * the attempts of an association.
 */
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class TestComponentsTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private TestUtil TU;

    private String personId;
    private String courseId;
    private String courseOfferingId;
    private String testComponentId;
    private String testOfferingId;
    private String associationId;

    private String read(String file) throws Exception {
        return new String(Files.readAllBytes(Paths.get("src/test/resources/" + file)), StandardCharsets.UTF_8);
    }

    private WebTestClient.ResponseSpec send(String method, String uri, String body) {
        WebTestClient.RequestBodySpec spec = webTestClient.method(org.springframework.http.HttpMethod.valueOf(method))
                .uri(uri)
                .header("Authorization", TU.authHeaderForTest())
                .contentType(MediaType.APPLICATION_JSON);
        return body == null ? spec.exchange() : spec.bodyValue(body).exchange();
    }

    @BeforeEach
    void createData() throws Exception {
        personId = UUID.randomUUID().toString();
        send("POST", "/persons", read("person_template.json")
                .replace("--PERSON_ID_TOBEINFORMED--", personId)
                .replace("--PERSON_CODE_TOBEINFORMED--", TU.genRandomCode()))
                .expectStatus().isOk();

        courseId = UUID.randomUUID().toString();
        send("POST", "/courses", TU.getPayload("course_template", "COURSE", courseId, TU.genRandomCode()))
                .expectStatus().isOk();

        courseOfferingId = UUID.randomUUID().toString();
        send("POST", "/course-offerings", read("courseOffering_template.json")
                .replace("--OFFERING_ID_TOBEINFORMED--", courseOfferingId)
                .replace("--OFFERING_CODE_TOBEINFORMED--", TU.genRandomCode())
                .replace("--COURSE_ID_TOBEINFORMED--", courseId))
                .expectStatus().isCreated();

        testComponentId = UUID.randomUUID().toString();
        testOfferingId = UUID.randomUUID().toString();
        associationId = UUID.randomUUID().toString();
    }

    @AfterEach
    void deleteData() {
        send("DELETE", "/test-component-offering-associations/" + associationId, null);
        send("DELETE", "/test-component-offerings/" + testOfferingId, null);
        send("DELETE", "/test-components/" + testComponentId, null);
        send("DELETE", "/course-offerings/" + courseOfferingId, null);
        send("DELETE", "/courses/" + courseId, null);
    }

    private void putTestComponent() {
        String component = """
                {
                  "componentId": "%s",
                  "primaryCode": {"codeType": "identifier", "code": "%s"},
                  "componentType": "digital_test",
                  "name": [{"language": "en-GB", "value": "Statistics final exam"}],
                  "abbreviation": "STAT-EXAM",
                  "teachingLanguages": ["en"],
                  "duration": "PT3H",
                  "extraDuration": "PT30M",
                  "resultValueType": "grade_0_10",
                  "attempts": 2,
                  "passFrom": "5.5",
                  "state": "active",
                  "courseId": "%s"
                }
                """.formatted(testComponentId, TU.genRandomCode(), courseId);
        send("PUT", "/test-components/" + testComponentId, component).expectStatus().is2xxSuccessful();
    }

    private void putTestComponentOffering() {
        String offering = """
                {
                  "testComponentOfferingId": "%s",
                  "primaryCode": {"codeType": "identifier", "code": "%s"},
                  "name": [{"language": "en-GB", "value": "Statistics final exam, January"}],
                  "abbreviation": "STAT-EXAM-JAN",
                  "description": [{"language": "en-GB", "value": "First sitting"}],
                  "teachingLanguages": ["en"],
                  "modesOfDelivery": ["presential"],
                  "startDateTime": "2027-01-15T09:00:00Z",
                  "endDateTime": "2027-01-15T12:00:00Z",
                  "testComponentId": "%s",
                  "courseOfferingIds": ["%s"],
                  "resultWeight": 40,
                  "documents": [{"documentId": "rules-1", "documentType": "instructions", "documentName": "Exam rules"}]
                }
                """.formatted(testOfferingId, TU.genRandomCode(), testComponentId, courseOfferingId);
        send("PUT", "/test-component-offerings/" + testOfferingId, offering).expectStatus().isCreated();
    }

    @Test
    void testComponentAndItsOffering() {
        putTestComponent();

        send("GET", "/test-components/" + testComponentId + "?expand=course", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.componentId").isEqualTo(testComponentId)
                .jsonPath("$.componentType").isEqualTo("digital_test")
                .jsonPath("$.attempts").isEqualTo(2)
                .jsonPath("$.extraDuration").isEqualTo("PT30M")
                .jsonPath("$.courseId").isEqualTo(courseId)
                .jsonPath("$.course.courseId").isEqualTo(courseId);

        send("GET", "/courses/" + courseId + "/test-components", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items[0].componentId").isEqualTo(testComponentId);

        putTestComponentOffering();

        send("GET", "/test-component-offerings/" + testOfferingId + "?expand=test_component", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.testComponentOfferingId").isEqualTo(testOfferingId)
                .jsonPath("$.testComponentId").isEqualTo(testComponentId)
                .jsonPath("$.testComponent.componentId").isEqualTo(testComponentId)
                .jsonPath("$.courseOfferingIds[0]").isEqualTo(courseOfferingId)
                .jsonPath("$.resultWeight").isEqualTo(40)
                .jsonPath("$.documents[0].documentType").isEqualTo("instructions");

        send("GET", "/test-components/" + testComponentId + "/test-component-offerings", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items[0].testComponentOfferingId").isEqualTo(testOfferingId);

        send("GET", "/course-offerings/" + courseOfferingId + "/test-component-offerings", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(1);

        send("GET", "/courses/" + courseId + "/test-component-offerings", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items[0].testComponentOfferingId").isEqualTo(testOfferingId);

        // a test component offering is not a learning component offering
        send("GET", "/learning-component-offerings/" + testOfferingId, null)
                .expectStatus().isNotFound();
    }

    @Test
    void associationWithAttempts() {
        putTestComponent();
        putTestComponentOffering();

        String association = """
                {
                  "associationId": "%s",
                  "testComponentOfferingId": "%s",
                  "personId": "%s",
                  "role": "student",
                  "state": "associated"
                }
                """.formatted(associationId, testOfferingId, personId);

        send("PUT", "/test-component-offering-associations/" + associationId, association)
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.testComponentOfferingId").isEqualTo(testOfferingId);

        send("GET", "/test-component-offering-associations/" + associationId + "?expand=test_component_offering", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.testComponentOffering.testComponentOfferingId").isEqualTo(testOfferingId);

        send("GET", "/persons/" + personId + "/test-component-offering-associations", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items[0].associationId").isEqualTo(associationId);

        send("GET", "/test-component-offerings/" + testOfferingId + "/test-component-offering-associations", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(1);

        String attemptId = UUID.randomUUID().toString();
        send("PUT", "/test-component-offering-associations/" + associationId
                + "/test-component-offering-association-attempt/" + attemptId,
                "{\"state\": \"associated\", \"attendance\": \"present\", \"startDateTime\": \"2027-01-15T09:00:00Z\"}")
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.attemptId").isEqualTo(attemptId)
                .jsonPath("$.testComponentOfferingAssociationId").isEqualTo(associationId);

        send("PATCH", "/test-component-offering-associations-attempt/" + attemptId,
                "{\"state\": \"finished\", \"result\": {\"state\": \"completed\", \"pass\": \"passed\", \"score\": \"7.5\", \"weight\": 40},"
                + " \"documents\": [{\"documentId\": \"made-1\", \"documentType\": \"test_made\"}]}")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.state").isEqualTo("finished")
                .jsonPath("$.attendance").isEqualTo("present")
                .jsonPath("$.result.score").isEqualTo("7.5")
                .jsonPath("$.startDateTime").isEqualTo("2027-01-15T09:00:00Z");

        send("GET", "/test-component-offering-associations-attempt/" + attemptId, null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.documents[0].documentType").isEqualTo("test_made");

        send("GET", "/test-component-offering-associations/" + associationId + "/test-component-offering-association-attempts", null)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(1)
                .jsonPath("$.items[0].attemptId").isEqualTo(attemptId);

        // the same id is not a course offering association
        send("GET", "/course-offering-associations/" + associationId, null)
                .expectStatus().isNotFound();
    }
}
