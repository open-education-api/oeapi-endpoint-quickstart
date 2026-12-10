package oeapi.model;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

import oeapi.validation.ValidEnumYaml;

/**
 * OEAPI v6 TestComponent: a test, exam or assessment that is part of a course.
 * Shares the education properties (name, teachingLanguages, learning outcomes...)
 * with programmes, courses and learning components.
 */
@Entity(name = "test_component")
public class TestComponent extends oeapiEducation {

    @Id
    @Column(name = "test_component_id")
    private String componentId = UUID.randomUUID().toString();

    @ValidEnumYaml(yamlfile = "testComponentType.yml")
    private String componentType;

    private String extraDuration;

    @ValidEnumYaml(yamlfile = "resultValueType.yml")
    private String resultValueType;

    private Integer attempts;

    private String passFrom;

    @ValidEnumYaml(yamlfile = "componentState.yml")
    private String state;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = true)
    @JsonIgnore
    private Course course;

    @ManyToOne
    @JoinColumn(name = "organisation_id", nullable = true)
    @JsonIgnore
    private Organisation organisation;

    @ManyToOne
    @JoinColumn(name = "parent_id", nullable = true)
    @JsonIgnore
    private TestComponent parent;

    // Ids of the test components whose parent is this one; filled by TestComponentService
    @Transient
    @JsonIgnore
    private List<String> childIds;

    public TestComponent() {
    }

    @JsonIgnore
    public List<String> getChildIds() {
        return childIds;
    }

    @JsonIgnore
    public void setChildIds(List<String> childIds) {
        this.childIds = childIds;
    }

    public TestComponent(String componentId) {
        this.componentId = componentId;
    }

    public String getComponentId() {
        return componentId;
    }

    public void setComponentId(String componentId) {
        this.componentId = componentId;
    }

    public String getComponentType() {
        return componentType;
    }

    public void setComponentType(String componentType) {
        this.componentType = componentType;
    }

    public String getExtraDuration() {
        return extraDuration;
    }

    public void setExtraDuration(String extraDuration) {
        this.extraDuration = extraDuration;
    }

    public String getResultValueType() {
        return resultValueType;
    }

    public void setResultValueType(String resultValueType) {
        this.resultValueType = resultValueType;
    }

    public Integer getAttempts() {
        return attempts;
    }

    public void setAttempts(Integer attempts) {
        this.attempts = attempts;
    }

    public String getPassFrom() {
        return passFrom;
    }

    public void setPassFrom(String passFrom) {
        this.passFrom = passFrom;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @JsonIgnore
    public Course getCourse() {
        return course;
    }

    @JsonIgnore
    public void setCourse(Course course) {
        this.course = course;
    }

    @JsonIgnore
    public Organisation getOrganisation() {
        return organisation;
    }

    @JsonIgnore
    public void setOrganisation(Organisation organisation) {
        this.organisation = organisation;
    }

    @JsonIgnore
    public TestComponent getParent() {
        return parent;
    }

    @JsonIgnore
    public void setParent(TestComponent parent) {
        this.parent = parent;
    }
}
