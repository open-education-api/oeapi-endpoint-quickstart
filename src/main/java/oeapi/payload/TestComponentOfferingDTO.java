package oeapi.payload;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import oeapi.model.CourseOffering;
import oeapi.model.Document;
import oeapi.model.Room;
import oeapi.model.TestComponent;

/**
 * OEAPI v6 TestComponentOffering.
 */
@JsonPropertyOrder({"testComponentOfferingId", "primaryCode", "componentId", "courseOfferingIds", "roomIds"})
public class TestComponentOfferingDTO extends OfferingDTO {

    // v6 publishes the test component as componentId / component
    @JsonIgnore
    private String componentId;

    // Named after the v6 expand value (test_component), published as "component";
    // getComponent() and setComponent() keep the entity property name for ModelMapper.
    @JsonIgnore
    @oeapiDTOExpandable("component")
    public TestComponent testComponent;

    // ?expand=rooms
    @JsonIgnore
    @oeapiDTOExpandable
    public List<Room> rooms;

    // The entity keeps one room and one course offering; v6 publishes lists of ids
    @JsonIgnore
    private Room room;

    @JsonIgnore
    private CourseOffering courseOffering;

    @JsonProperty("resultWeight")
    private Integer resultWeight;

    @JsonProperty("documents")
    private List<Document> documents;

    @JsonProperty("testComponentOfferingId")
    // Not named getTestComponentOfferingId(): ModelMapper must not see a second candidate for offeringId
    public String testComponentOfferingId() {
        return getOfferingId();
    }

    @JsonProperty("testComponentOfferingId")
    public void testComponentOfferingId(String id) {
        setOfferingId(id);
    }

    @JsonIgnore
    public TestComponent getComponent() {
        return testComponent;
    }

    @JsonIgnore
    public void setComponent(TestComponent component) {
        this.testComponent = component;
        this.componentId = component == null ? null : component.getComponentId();
    }

    @JsonProperty("componentId")
    public String componentId() {
        return componentId;
    }

    @JsonProperty("componentId")
    public void componentId(String componentId) {
        this.componentId = componentId;
        if (componentId == null) {
            this.testComponent = null;
        } else if (this.testComponent == null || !componentId.equals(this.testComponent.getComponentId())) {
            this.testComponent = new TestComponent(componentId);
        }
    }

    @JsonIgnore
    public Room getRoom() {
        return room;
    }

    @JsonIgnore
    public void setRoom(Room room) {
        this.room = room;
        this.rooms = room == null ? null : new ArrayList<>(List.of(room));
    }

    @JsonIgnore
    public CourseOffering getCourseOffering() {
        return courseOffering;
    }

    @JsonIgnore
    public void setCourseOffering(CourseOffering courseOffering) {
        this.courseOffering = courseOffering;
    }

    @JsonProperty("roomIds")
    public List<String> roomIdList() {
        List<String> ids = new ArrayList<>();
        if (room != null) {
            ids.add(room.getRoomId());
        }
        return ids;
    }

    @JsonProperty("roomIds")
    public void roomIdsFromList(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            setRoom(null);
        } else {
            Room stub = new Room();
            stub.setRoomId(ids.get(0));
            setRoom(stub);
        }
    }

    @JsonProperty("courseOfferingIds")
    public List<String> courseOfferingIdList() {
        List<String> ids = new ArrayList<>();
        if (courseOffering != null) {
            ids.add(courseOffering.getOfferingId());
        }
        return ids;
    }

    @JsonProperty("courseOfferingIds")
    public void courseOfferingIdsFromList(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            this.courseOffering = null;
        } else {
            CourseOffering stub = new CourseOffering();
            stub.setOfferingId(ids.get(0));
            this.courseOffering = stub;
        }
    }

    public Integer getResultWeight() {
        return resultWeight;
    }

    public void setResultWeight(Integer resultWeight) {
        this.resultWeight = resultWeight;
    }

    public List<Document> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }
}
