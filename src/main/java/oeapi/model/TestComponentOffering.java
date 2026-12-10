package oeapi.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import oeapi.converter.oeapiDocumentListConverter;

/**
 * OEAPI v6 TestComponentOffering: a test component offered at a given time
 * (exam session, resit...). Stored in the offering table like the other
 * offerings; its relations use their own columns, and its fields have names
 * of their own so they do not clash with the sibling ComponentOffering.
 */
@Entity
@DiscriminatorValue("TestComponentOffering")
public class TestComponentOffering extends Offering {

    @ManyToOne
    @JoinColumn(name = "test_component_id", nullable = true)
    @JsonIgnore
    private TestComponent testComponent;

    @ManyToOne
    @JoinColumn(name = "test_room_id", nullable = true)
    @JsonIgnore
    private Room testRoom;

    @ManyToOne
    @JoinColumn(name = "test_course_offering_id", nullable = true)
    @JsonIgnore
    private CourseOffering testCourseOffering;

    @Column(name = "test_result_weight")
    private Integer testResultWeight;

    @Column(name = "test_documents", columnDefinition = "text")
    @Convert(converter = oeapiDocumentListConverter.class)
    private List<Document> testDocuments;

    @Override
    public String getOfferingType() {
        return "test_component";
    }

    @JsonIgnore
    public TestComponent getComponent() {
        return testComponent;
    }

    @JsonIgnore
    public void setComponent(TestComponent component) {
        this.testComponent = component;
    }

    @JsonIgnore
    public Room getRoom() {
        return testRoom;
    }

    @JsonIgnore
    public void setRoom(Room room) {
        this.testRoom = room;
    }

    @JsonIgnore
    public CourseOffering getCourseOffering() {
        return testCourseOffering;
    }

    @JsonIgnore
    public void setCourseOffering(CourseOffering courseOffering) {
        this.testCourseOffering = courseOffering;
    }

    public Integer getResultWeight() {
        return testResultWeight;
    }

    public void setResultWeight(Integer resultWeight) {
        this.testResultWeight = resultWeight;
    }

    public List<Document> getDocuments() {
        return testDocuments;
    }

    public void setDocuments(List<Document> documents) {
        this.testDocuments = documents;
    }
}
