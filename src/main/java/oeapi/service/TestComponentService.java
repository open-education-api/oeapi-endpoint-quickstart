package oeapi.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import oeapi.controller.oeapiDTOMapper;
import oeapi.model.Course;
import oeapi.model.ModeOfDelivery;
import oeapi.model.Organisation;
import oeapi.model.TestComponent;
import oeapi.oeapiException;
import oeapi.oeapiUtils;
import oeapi.payload.TestComponentDTO;
import oeapi.repository.ModeOfDeliveryRepository;
import oeapi.repository.TestComponentRepository;

/**
 * OEAPI v6 test components.
 */
@Service
@Transactional
public class TestComponentService extends oeapiEndpointDTOService<TestComponent, TestComponentRepository, TestComponentDTO>
        implements oeapiRelationalModelInterface<TestComponent> {

    @Autowired
    private LearningOutcomeService learningOutcomeService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private OrganisationService organisationService;

    @Autowired
    private ModeOfDeliveryRepository modeOfDeliveryRepository;

    public TestComponentService() {
        super();
        this.initializeMapper();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void initializeMapper() {
        super.setMapper((oeapiDTOMapper<TestComponent, TestComponentDTO>) new oeapiDTOMapper(
                TestComponent.class, TestComponentDTO.class, null, Arrays.asList()));
    }

    @Override
    public TestComponent create(TestComponent component) {
        return super.create(normalizeAttributes(checkRelations(component)));
    }

    @Override
    public TestComponent update(TestComponent component) {
        return super.update(normalizeAttributes(checkRelations(component)));
    }

    public Page<TestComponent> getByCourseId(String courseId, Pageable pageable) {
        return withChildIds(repository.findByCourse_CourseId(courseId, pageable));
    }

    public List<TestComponent> getByCourseId(String courseId) {
        return repository.findByCourse_CourseId(courseId);
    }

    public Page<TestComponent> getByOrganisationId(String organisationId, Pageable pageable) {
        return withChildIds(repository.findByOrganisation_OrganisationId(organisationId, pageable));
    }

    // ---- OEAPI v6 childIds: the test components whose parent is this one ----

    @Override
    public Optional<TestComponent> getById(String id) {
        Optional<TestComponent> component = super.getById(id);
        component.ifPresent(this::fillChildIds);
        return component;
    }

    @Override
    public Page<TestComponent> getAll(Pageable pageable) {
        return withChildIds(super.getAll(pageable));
    }

    private TestComponent fillChildIds(TestComponent component) {
        component.setChildIds(repository.findByParent_ComponentId(component.getComponentId()).stream()
                .map(TestComponent::getComponentId).toList());
        return component;
    }

    private Page<TestComponent> withChildIds(Page<TestComponent> page) {
        page.forEach(this::fillChildIds);
        return page;
    }

    @Override
    public boolean delete(String id) {
        TestComponent component = getById(id).orElseThrow(() -> new oeapiException(HttpStatus.NOT_FOUND,
                "TestComponent not found", "TestComponent [" + id + "] not found"));
        // Children keep existing without parent
        for (TestComponent child : repository.findByParent_ComponentId(id)) {
            child.setParent(null);
            repository.save(child);
        }
        if (component.getModesOfDelivery() != null) {
            component.getModesOfDelivery().clear();
        }
        super.delete(id);
        return true;
    }

    @Override
    public TestComponent checkRelations(TestComponent component) {
        Optional<Organisation> organisation = component.getOrganisation() != null
                ? organisationService.manageRelated(component.getOrganisation())
                : organisationService.getDefault();
        organisation.ifPresent(component::setOrganisation);

        if (component.getCourse() != null) {
            String courseId = component.getCourse().getCourseId();
            Course course = courseService.getById(courseId).orElseThrow(() -> new oeapiException(HttpStatus.BAD_REQUEST,
                    "TestComponent not saved", "Course [" + courseId + "] not found"));
            component.setCourse(course);
        }

        if (component.getParent() != null) {
            String parentId = component.getParent().getComponentId();
            if (parentId != null && parentId.equals(component.getComponentId())) {
                throw new oeapiException(HttpStatus.BAD_REQUEST, "TestComponent not saved", "A test component cannot be its own parent");
            }
            component.setParent(getById(parentId).orElseThrow(() -> new oeapiException(HttpStatus.BAD_REQUEST,
                    "TestComponent not saved", "Parent test component [" + parentId + "] not found")));
        }
        return component;
    }

    @Override
    public TestComponent normalizeAttributes(TestComponent component) {
        learningOutcomeService.link(component, component.getComponentId() == null ? null
                : getById(component.getComponentId()).orElse(null));

        if (component.getModesOfDelivery() != null) {
            List<ModeOfDelivery> modes = new ArrayList<>();
            for (ModeOfDelivery delivery : component.getModesOfDelivery()) {
                modes.add(modeOfDeliveryRepository.findModeOfDeliveryByName(delivery.getName()).orElseGet(() -> {
                    ModeOfDelivery mode = new ModeOfDelivery();
                    mode.setName(delivery.getName());
                    return modeOfDeliveryRepository.save(mode);
                }));
            }
            component.setModesOfDelivery(modes);
        }
        return component;
    }

    @Override
    public Optional<TestComponent> manageRelated(TestComponent related) {
        Optional<TestComponent> existing = getById(related.getComponentId());
        if (existing.isEmpty()) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Check TestComponent or componentId",
                    "Element [" + related.getComponentId() + "] not found");
        }
        return existing;
    }

    @Override
    public TestComponent autoGenerateBasicItem(String id) {
        TestComponent component = new TestComponent(id);
        component.setPrimaryCode(oeapiUtils.defaultPrimaryCode("identifier", id + "-AutoGenerated"));
        component.setTeachingLanguages(List.of("en"));
        component.setName(oeapiUtils.defaultName());
        component.setAbbreviation("AUTO-" + id);
        component.setComponentType("unknown");
        return component;
    }

    @Override
    public TestComponent autoGenerateBasicItem() {
        return autoGenerateBasicItem(UUID.randomUUID().toString() + "-Autogenerated-TestComponent");
    }
}
