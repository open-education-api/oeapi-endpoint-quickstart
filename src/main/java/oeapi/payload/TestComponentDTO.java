package oeapi.payload;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import oeapi.model.Course;
import oeapi.model.TestComponent;
import oeapi.validation.ValidEnumYaml;

/**
 * OEAPI v6 TestComponent.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({"componentId", "primaryCode", "name", "abbreviation", "componentType", "teachingLanguages",
    "extraDuration", "resultValueType", "attempts", "passFrom", "state", "courseId", "parentId", "childIds"})
public class TestComponentDTO extends oeapiEducationDTO {

    @JsonProperty("componentId")
    private String componentId = UUID.randomUUID().toString();

    @JsonProperty("componentType")
    @ValidEnumYaml(yamlfile = "testComponentType.yml")
    private String componentType;

    private String extraDuration;

    @ValidEnumYaml(yamlfile = "resultValueType.yml")
    private String resultValueType;

    private Integer attempts;

    private String passFrom;

    @ValidEnumYaml(yamlfile = "componentState.yml")
    private String state;

    // "courseId" holds the id, "course" the object when ?expand=course
    @JsonProperty("courseId")
    private String courseId;

    @JsonIgnore
    @oeapiDTOExpandable
    public Course course;

    @JsonProperty("parentId")
    private String parentId;

    @JsonIgnore
    @oeapiDTOExpandable
    public TestComponent parent;

    @JsonProperty("childIds")
    private List<String> childIds;

    public List<String> getChildIds() {
        return childIds;
    }

    public void setChildIds(List<String> childIds) {
        this.childIds = childIds;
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
        this.courseId = course == null ? null : course.getCourseId();
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
        if (courseId == null) {
            this.course = null;
        } else if (this.course == null || !courseId.equals(this.course.getCourseId())) {
            this.course = new Course(courseId);
        }
    }

    @JsonIgnore
    public TestComponent getParent() {
        return parent;
    }

    @JsonIgnore
    public void setParent(TestComponent parent) {
        this.parent = parent;
        this.parentId = parent == null ? null : parent.getComponentId();
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
        if (parentId == null) {
            this.parent = null;
        } else if (this.parent == null || !parentId.equals(this.parent.getComponentId())) {
            this.parent = new TestComponent(parentId);
        }
    }
}
