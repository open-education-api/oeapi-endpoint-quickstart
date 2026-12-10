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
import org.springframework.web.bind.annotation.RestController;

import oeapi.controller.requestparameters.oeapiRequestParam;
import oeapi.model.TestComponentOffering;
import oeapi.model.TestComponentOfferingAssociationAttempt;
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

    @GetMapping(value = "/{id}/test-component-offering-association-attempts", produces = "application/json")
    public ResponseEntity<?> getAttempts(@PathVariable String id, @ModelAttribute oeapiRequestParam requestParam) {
        attemptService.association(id);
        return oeapiOfferingLists.page(requestParam, attemptService.getByAssociationId(id));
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
