package oeapi.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

import oeapi.converter.oeapiDocumentListConverter;
import oeapi.converter.oeapiStringListJsonConverter;
import oeapi.converter.oeapiResultConverter;
import oeapi.converter.oeapiUnitaListConsumerConverter;
import oeapi.validation.ValidEnumYaml;

/**
 * OEAPI v6 TestComponentOfferingAssociationAttempt: one attempt of a person at
 * a test component offering (sitting an exam, handing in an assignment...).
 * The entity is published as is; the association is referenced by id.
 */
@Entity(name = "test_component_offering_association_attempt")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({"attemptId", "testComponentOfferingAssociationId", "opportunity", "attempt", "state",
    "startDateTime", "endDateTime", "roomIds", "attendance", "irregularities", "coordinatorId", "documents",
    "result", "consumers"})
public class TestComponentOfferingAssociationAttempt {

    @Id
    @Column(name = "attempt_id")
    private String attemptId = UUID.randomUUID().toString();

    @ManyToOne
    @JoinColumn(name = "association_id", nullable = false)
    @JsonIgnore
    private OfferingAssociation association;

    // Association id read from a request body, resolved by the service
    @Transient
    @JsonIgnore
    private String requestedAssociationId;

    // e.g. the exam period the attempt belongs to
    private String opportunity;

    // number of the attempt
    @Column(name = "attempt_number")
    private Integer attempt;

    @ValidEnumYaml(yamlfile = "attemptState.yml")
    private String state;

    @ValidEnumYaml(yamlfile = "attendance.yml")
    private String attendance;

    private OffsetDateTime startDateTime;

    private OffsetDateTime endDateTime;

    @Column(columnDefinition = "text")
    @Convert(converter = oeapiStringListJsonConverter.class)
    private List<String> roomIds;

    @Column(columnDefinition = "text")
    private String irregularities;

    // person (e.g. invigilator) in charge of the attempt
    private String coordinatorId;

    @Column(columnDefinition = "text")
    @Convert(converter = oeapiResultConverter.class)
    private Result result;

    @Column(columnDefinition = "text")
    @Convert(converter = oeapiDocumentListConverter.class)
    private List<Document> documents;

    @Column(columnDefinition = "text")
    @Convert(converter = oeapiUnitaListConsumerConverter.class)
    private List<Consumer> consumers;


    public String getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(String attemptId) {
        this.attemptId = attemptId;
    }

    @JsonIgnore
    public OfferingAssociation getAssociation() {
        return association;
    }

    @JsonIgnore
    public void setAssociation(OfferingAssociation association) {
        this.association = association;
        this.requestedAssociationId = null;
    }

    @JsonProperty("testComponentOfferingAssociationId")
    public String testComponentOfferingAssociationId() {
        if (requestedAssociationId != null) {
            return requestedAssociationId;
        }
        return association == null ? null : association.getAssociationId();
    }

    @JsonProperty("testComponentOfferingAssociationId")
    public void testComponentOfferingAssociationId(String id) {
        this.requestedAssociationId = id;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getAttendance() {
        return attendance;
    }

    public void setAttendance(String attendance) {
        this.attendance = attendance;
    }

    public OffsetDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(OffsetDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public OffsetDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(OffsetDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    public List<Document> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }

    public List<Consumer> getConsumers() {
        return consumers;
    }

    public void setConsumers(List<Consumer> consumers) {
        this.consumers = consumers;
    }

    public String getOpportunity() {
        return opportunity;
    }

    public void setOpportunity(String opportunity) {
        this.opportunity = opportunity;
    }

    public Integer getAttempt() {
        return attempt;
    }

    public void setAttempt(Integer attempt) {
        this.attempt = attempt;
    }

    public List<String> getRoomIds() {
        return roomIds;
    }

    public void setRoomIds(List<String> roomIds) {
        this.roomIds = roomIds;
    }

    public String getIrregularities() {
        return irregularities;
    }

    public void setIrregularities(String irregularities) {
        this.irregularities = irregularities;
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public void setCoordinatorId(String coordinatorId) {
        this.coordinatorId = coordinatorId;
    }
}
