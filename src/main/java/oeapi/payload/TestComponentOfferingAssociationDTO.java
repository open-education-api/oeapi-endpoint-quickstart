package oeapi.payload;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * OEAPI v6 TestComponentOfferingAssociation. Its result uses "weight" (see
 * Result); the attempts made are a sub resource.
 */
public class TestComponentOfferingAssociationDTO extends OfferingAssociationDTO {

    @JsonProperty("testComponentOfferingId")
    public String testComponentOfferingId() {
        return getOfferingId();
    }

    @JsonProperty("testComponentOfferingId")
    public void testComponentOfferingId(String id) {
        setOfferingId(id);
    }
}
