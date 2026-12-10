package oeapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import oeapi.oeapiException;
import oeapi.oeapiUtils;
import oeapi.model.Result;
import oeapi.model.TestComponentOfferingAssociationAttempt;
import oeapi.service.TestComponentOfferingAssociationAttemptService;

/**
 * OEAPI v6 /test-component-offering-associations-attempt/{attemptId}: GET, PUT
 * and PATCH of one attempt. DELETE is an implementation extension.
 *
 * In v6 the PATCH body is the Result of the attempt. A body with properties of
 * the attempt itself (attendance, state with other attempt fields...) is merged
 * into the attempt instead, as an extension.
 */
@RestController
@RequestMapping("/test-component-offering-associations-attempt")
public class TestComponentOfferingAssociationAttemptController {

    @Autowired
    private TestComponentOfferingAssociationAttemptService service;

    @GetMapping(value = "/{attemptId}", produces = "application/json")
    public ResponseEntity<?> get(@PathVariable String attemptId) {
        return ResponseEntity.ok(find(attemptId));
    }

    /** Creates or replaces the attempt; testComponentOfferingAssociationId is required in the body. */
    @PutMapping(value = "/{attemptId}", produces = "application/json")
    public ResponseEntity<?> put(@PathVariable String attemptId, @RequestBody TestComponentOfferingAssociationAttempt attempt) {
        boolean exists = service.getById(attemptId).isPresent();
        if (exists && attempt.testComponentOfferingAssociationId() == null) {
            attempt.testComponentOfferingAssociationId(find(attemptId).testComponentOfferingAssociationId());
        }
        attempt.setAttemptId(attemptId);
        TestComponentOfferingAssociationAttempt saved = service.save(attempt, null);
        return ResponseEntity.status(exists ? HttpStatus.OK : HttpStatus.CREATED).body(saved);
    }

    /** Properties that only an attempt has: a body with one of them is not a Result. */
    private static final java.util.Set<String> ATTEMPT_ONLY = java.util.Set.of("attemptId", "opportunity", "attempt",
            "startDateTime", "endDateTime", "roomIds", "attendance", "irregularities", "coordinatorId", "result",
            "testComponentOfferingAssociationId");

    /** OEAPI v6 PATCH: the body is the Result of the attempt (extension: attempt properties are merged). */
    @PatchMapping(value = "/{attemptId}", produces = "application/json")
    public ResponseEntity<?> patch(@PathVariable String attemptId, @RequestBody String patch) {
        TestComponentOfferingAssociationAttempt current = find(attemptId);
        String associationId = current.testComponentOfferingAssociationId();
        TestComponentOfferingAssociationAttempt patched;
        try {
            tools.jackson.databind.JsonNode body = oeapiUtils.ooapiObjectMapper().readTree(patch);
            boolean isResult = body.isObject() && body.properties().stream().map(java.util.Map.Entry::getKey).noneMatch(ATTEMPT_ONLY::contains);
            if (isResult) {
                Result result = current.getResult() == null ? new Result() : current.getResult();
                current.setResult(oeapiUtils.ooapiObjectMapper().readerForUpdating(result).readValue(body));
                patched = current;
            } else {
                patched = oeapiUtils.ooapiObjectMapper().readerForUpdating(current).readValue(body);
            }
        } catch (RuntimeException ex) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Invalid PATCH body", ex.getMessage());
        }
        patched.setAttemptId(attemptId);
        if (!associationId.equalsIgnoreCase(patched.testComponentOfferingAssociationId())) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Invalid PATCH body",
                    "An attempt cannot be moved to another association");
        }
        return ResponseEntity.ok(service.save(patched, associationId));
    }

    @DeleteMapping("/{attemptId}")
    public ResponseEntity<?> delete(@PathVariable String attemptId) {
        find(attemptId);
        service.delete(attemptId);
        return ResponseEntity.ok().build();
    }

    private TestComponentOfferingAssociationAttempt find(String attemptId) {
        return service.getById(attemptId).orElseThrow(() -> new oeapiException(HttpStatus.NOT_FOUND,
                "TestComponentOfferingAssociationAttempt not found",
                "There is no TestComponentOfferingAssociationAttempt with Id: " + attemptId));
    }
}
