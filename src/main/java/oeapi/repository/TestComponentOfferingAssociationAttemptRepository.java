package oeapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import oeapi.model.TestComponentOfferingAssociationAttempt;

public interface TestComponentOfferingAssociationAttemptRepository
        extends JpaRepository<TestComponentOfferingAssociationAttempt, String> {

    List<TestComponentOfferingAssociationAttempt> findByAssociation_AssociationId(String associationId);

    void deleteByAssociation_AssociationId(String associationId);
}
