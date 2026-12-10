package oeapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import oeapi.controller.requestparameters.oeapiRequestParam;
import oeapi.model.TestComponentOffering;
import oeapi.model.TestComponentOfferingAssociationAttempt;
import oeapi.oeapiException;
import oeapi.payload.TestComponentOfferingAssociationDTO;
import oeapi.service.TestComponentOfferingAssociationAttemptService;

/**
 * OEAPI v6 /test-component-offering-associations and the attempts made in each
 * association.
 */
@RestController
@RequestMapping("/test-component-offering-associations")
public class TestComponentOfferingAssociationController
        extends oeapiTypedAssociationController<TestComponentOffering, TestComponentOfferingAssociationDTO> {

    @Autowired
    private TestComponentOfferingAssociationAttemptService attemptService;

    @Override
    protected Class<TestComponentOffering> offeringType() {
        return TestComponentOffering.class;
    }

    @Override
    protected Class<TestComponentOfferingAssociationDTO> dtoType() {
        return TestComponentOfferingAssociationDTO.class;
    }

    @Override
    protected String offeringExpandName() {
        return "test_component_offering";
    }

    @Override
    protected Object offeringDTO(TestComponentOffering offering) {
        return offeringService.testComponentOfferingMapper().toDTO(offering);
    }

    /** The attempts of this association, filtered by attendance, state and resultState. */
    @GetMapping(value = "/{id}/test-component-offering-association-attempts", produces = "application/json")
    public ResponseEntity<?> getAttempts(@PathVariable String id, @ModelAttribute oeapiRequestParam requestParam,
            @RequestParam(required = false) String attendance,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String resultState) {
        attemptService.association(id);
        return oeapiOfferingLists.page(requestParam, attemptService.getByAssociationId(id).stream()
                .filter(a -> attendance == null || attendance.equals(a.getAttendance()))
                .filter(a -> state == null || state.equals(a.getState()))
                .filter(a -> resultState == null || (a.getResult() != null && resultState.equals(a.getResult().getState())))
                .toList());
    }

    /**
     * OEAPI v6: the URL that starts the testing tool for this association. The
     * quickstart has no testing tool of its own, so it is the link of the test
     * component offering; 404 when the offering has none.
     */
    @GetMapping(value = "/{id}/url", produces = "application/json")
    public ResponseEntity<?> getUrl(@PathVariable String id) {
        TestComponentOffering offering = (TestComponentOffering) associationService.getById(id, TestComponentOffering.class)
                .orElseThrow(() -> notFound(id)).getOffering();
        String link = offering.getLink();
        if (link == null || link.isBlank()) {
            throw new oeapiException(HttpStatus.NOT_FOUND, "No URL",
                    "The test component offering of association " + id + " has no link");
        }
        return ResponseEntity.ok(mapper.writeValueAsString(link));
    }

    /** OEAPI v6 PUT: creates or replaces an attempt of this association. */
    @PutMapping(value = "/{id}/test-component-offering-association-attempt/{attemptId}", produces = "application/json")
    public ResponseEntity<?> putAttempt(@PathVariable String id, @PathVariable String attemptId,
            @RequestBody TestComponentOfferingAssociationAttempt attempt) {
        attempt.setAttemptId(attemptId);
        boolean exists = attemptService.getById(attemptId).isPresent();
        TestComponentOfferingAssociationAttempt saved = attemptService.save(attempt, id);
        return ResponseEntity.status(exists ? HttpStatus.OK : HttpStatus.CREATED).body(saved);
    }
}
