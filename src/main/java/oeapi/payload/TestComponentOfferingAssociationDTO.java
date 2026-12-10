package oeapi.payload;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import oeapi.model.Document;

/**
 * OEAPI v6 TestComponentOfferingAssociation. Its result uses "weight" (see
 * Result); the attempts made are a sub resource, listed here by attemptIds.
 */
@JsonPropertyOrder({"associationId", "role", "state", "remoteState", "startDateTime", "expectedEndDateTime",
    "actualEndDateTime", "extraDuration", "requiredPersonalNeeds", "attempt", "attendance", "irregularities",
    "documents", "result", "personId", "testComponentOfferingId", "attemptIds"})
public class TestComponentOfferingAssociationDTO extends OfferingAssociationDTO {

    @JsonProperty("extraDuration")
    private String extraDuration;

    @JsonProperty("requiredPersonalNeeds")
    private List<String> requiredPersonalNeeds;

    @JsonProperty("attempt")
    private Integer attempt;

    @JsonProperty("attendance")
    private String attendance;

    @JsonProperty("irregularities")
    private List<String> irregularities;

    @JsonProperty("documents")
    private List<Document> documents;

    // Read only: the attempts stored for this association
    @JsonProperty(value = "attemptIds", access = JsonProperty.Access.READ_ONLY)
    private List<String> attemptIds;

    @JsonProperty("testComponentOfferingId")
    public String testComponentOfferingId() {
        return getOfferingId();
    }

    @JsonProperty("testComponentOfferingId")
    public void testComponentOfferingId(String id) {
        setOfferingId(id);
    }

    public String getExtraDuration() {
        return extraDuration;
    }

    public void setExtraDuration(String extraDuration) {
        this.extraDuration = extraDuration;
    }

    public List<String> getRequiredPersonalNeeds() {
        return requiredPersonalNeeds;
    }

    public void setRequiredPersonalNeeds(List<String> requiredPersonalNeeds) {
        this.requiredPersonalNeeds = requiredPersonalNeeds;
    }

    public Integer getAttempt() {
        return attempt;
    }

    public void setAttempt(Integer attempt) {
        this.attempt = attempt;
    }

    public String getAttendance() {
        return attendance;
    }

    public void setAttendance(String attendance) {
        this.attendance = attendance;
    }

    public List<String> getIrregularities() {
        return irregularities;
    }

    public void setIrregularities(List<String> irregularities) {
        this.irregularities = irregularities;
    }

    public List<Document> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }

    public List<String> getAttemptIds() {
        return attemptIds;
    }

    public void setAttemptIds(List<String> attemptIds) {
        this.attemptIds = attemptIds;
    }
}
