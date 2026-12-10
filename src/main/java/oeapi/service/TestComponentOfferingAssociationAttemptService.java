package oeapi.service;

import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import oeapi.model.OfferingAssociation;
import oeapi.model.TestComponentOffering;
import oeapi.model.TestComponentOfferingAssociationAttempt;
import oeapi.oeapiException;
import oeapi.repository.TestComponentOfferingAssociationAttemptRepository;

/**
 * OEAPI v6 attempts of a test component offering association.
 */
@Service
@Transactional
public class TestComponentOfferingAssociationAttemptService {

    @Autowired
    private TestComponentOfferingAssociationAttemptRepository repository;

    @Autowired
    private OfferingAssociationService associationService;

    @Autowired
    private oeapi.repository.RoomRepository roomRepository;

    @Autowired
    private PersonService personService;

    public Optional<TestComponentOfferingAssociationAttempt> getById(String attemptId) {
        return repository.findById(attemptId);
    }

    public List<TestComponentOfferingAssociationAttempt> getByAssociationId(String associationId) {
        return repository.findByAssociation_AssociationId(associationId);
    }

    /** The test component offering association, or 404. */
    public OfferingAssociation association(String associationId) {
        return associationService.getById(associationId, TestComponentOffering.class)
                .orElseThrow(() -> new oeapiException(HttpStatus.NOT_FOUND, "TestComponentOfferingAssociation not found",
                        "There is no TestComponentOfferingAssociation with Id: " + associationId));
    }

    /**
     * Saves an attempt. The association comes from the URL when given, otherwise
     * from testComponentOfferingAssociationId in the body; both must agree.
     */
    public TestComponentOfferingAssociationAttempt save(TestComponentOfferingAssociationAttempt attempt, String associationIdFromUrl) {
        String fromBody = attempt.testComponentOfferingAssociationId();
        if (associationIdFromUrl != null && fromBody != null && !associationIdFromUrl.equalsIgnoreCase(fromBody)) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Error saving attempt",
                    "testComponentOfferingAssociationId in the body [" + fromBody + "] does not match the URL [" + associationIdFromUrl + "]");
        }
        String associationId = associationIdFromUrl != null ? associationIdFromUrl : fromBody;
        if (associationId == null) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Error saving attempt", "testComponentOfferingAssociationId is required");
        }
        OfferingAssociation association = associationIdFromUrl != null ? association(associationId)
                : associationService.getById(associationId, TestComponentOffering.class).orElseThrow(() -> new oeapiException(
                        HttpStatus.BAD_REQUEST, "Error saving attempt", "There is no TestComponentOfferingAssociation with Id: " + associationId));
        attempt.setAssociation(association);
        if (attempt.getRoomIds() != null) {
            for (String roomId : attempt.getRoomIds()) {
                if (roomId == null || roomRepository.findById(roomId).isEmpty()) {
                    throw new oeapiException(HttpStatus.BAD_REQUEST, "Error saving attempt", "Room [" + roomId + "] not found");
                }
            }
        }
        if (attempt.getCoordinatorId() != null && personService.getById(attempt.getCoordinatorId()).isEmpty()) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Error saving attempt",
                    "Coordinator [" + attempt.getCoordinatorId() + "] is not a person");
        }
        return repository.saveAndFlush(attempt);
    }

    public void delete(String attemptId) {
        repository.deleteById(attemptId);
    }
}
