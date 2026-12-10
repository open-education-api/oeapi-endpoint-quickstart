package oeapi.service;

import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import oeapi.controller.oeapiDTOMapper;
import oeapi.model.Course;
import oeapi.model.CourseOffering;
import oeapi.model.ModeOfDelivery;
import oeapi.model.Offering;
import oeapi.model.Organisation;
import oeapi.model.Programme;
import oeapi.model.ProgrammeOffering;
import oeapi.oeapiException;
import oeapi.oeapiUtils;
import oeapi.model.ComponentOffering;
import oeapi.payload.CourseOfferingDTO;
import oeapi.payload.LearningComponentOfferingDTO;
import oeapi.payload.OfferingDTO;
import oeapi.payload.ProgrammeOfferingDTO;
import oeapi.payload.TestComponentOfferingDTO;
import oeapi.model.TestComponent;
import oeapi.model.TestComponentOffering;
import oeapi.repository.TestComponentOfferingRepository;
import oeapi.repository.TestComponentRepository;
import oeapi.repository.ComponentOfferingRepository;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.stream.Collectors;
import oeapi.repository.ModeOfDeliveryRepository;
import oeapi.repository.OfferingRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 *
 * @author itziar.urrutia
 */
@Service
@Transactional
public class OfferingService extends oeapiEndpointDTOService<Offering, OfferingRepository, OfferingDTO> {

    static Logger logger = LoggerFactory.getLogger(OfferingService.class);

    @Autowired
    private ModeOfDeliveryRepository modeOfDeliveryRepository;

    @Autowired
    private OrganisationService organisationService;

    @Autowired
    private ProgrammeService programmeService;

    @Autowired
    private CourseService courseService;

    @Value("${ooapi.config.autoCreateOrgIfNotExists:false}")
    private boolean defaultAutoCreateOrgIfNotExists;

    @Autowired
    private ComponentOfferingRepository componentOfferingRepository;

    @Autowired
    private oeapiDTOMapperService typedMapperService;

    @Autowired
    private TestComponentOfferingRepository testComponentOfferingRepository;

    @Autowired
    private TestComponentRepository testComponentRepository;

    @Autowired
    private oeapi.repository.RoomRepository roomRepository;

    @Autowired
    private oeapi.repository.GroupRepository groupRepository;

    // ---- OEAPI v6 typed offerings ---------------------------------------------
    // v6 has no generic offering resource: course, programme and learning
    // component offerings are published with their own DTO and id.

    private oeapiDTOMapper<CourseOffering, CourseOfferingDTO> courseOfferingMapper;
    private oeapiDTOMapper<ProgrammeOffering, ProgrammeOfferingDTO> programmeOfferingMapper;
    private oeapiDTOMapper<ComponentOffering, LearningComponentOfferingDTO> learningComponentOfferingMapper;
    private oeapiDTOMapper<TestComponentOffering, TestComponentOfferingDTO> testComponentOfferingMapper;

    @PostConstruct
    public void registerTypedMappers() {
        courseOfferingMapper();
        programmeOfferingMapper();
        learningComponentOfferingMapper();
        testComponentOfferingMapper();
    }

    private <E, D> oeapiDTOMapper<E, D> typedMapper(Class<E> entity, Class<D> dto) {
        oeapiDTOMapper<E, D> mapper = new oeapiDTOMapper<>(entity, dto, null, Arrays.asList());
        // Offering.setId() is an alias of setOfferingId(): every *Id getter of the DTO
        // (courseId, organisationId...) is a candidate for it. Skip what is ambiguous;
        // offeringId itself is matched exactly.
        mapper.getModelMapper().getConfiguration().setAmbiguityIgnored(true);
        mapper.mapperService = typedMapperService;
        if (typedMapperService != null) {
            typedMapperService.register(mapper);
        }
        return mapper;
    }

    public synchronized oeapiDTOMapper<CourseOffering, CourseOfferingDTO> courseOfferingMapper() {
        if (courseOfferingMapper == null) {
            courseOfferingMapper = typedMapper(CourseOffering.class, CourseOfferingDTO.class);
        }
        return courseOfferingMapper;
    }

    public synchronized oeapiDTOMapper<ProgrammeOffering, ProgrammeOfferingDTO> programmeOfferingMapper() {
        if (programmeOfferingMapper == null) {
            programmeOfferingMapper = typedMapper(ProgrammeOffering.class, ProgrammeOfferingDTO.class);
        }
        return programmeOfferingMapper;
    }

    public synchronized oeapiDTOMapper<ComponentOffering, LearningComponentOfferingDTO> learningComponentOfferingMapper() {
        if (learningComponentOfferingMapper == null) {
            learningComponentOfferingMapper = typedMapper(ComponentOffering.class, LearningComponentOfferingDTO.class);
        }
        return learningComponentOfferingMapper;
    }

    public synchronized oeapiDTOMapper<TestComponentOffering, TestComponentOfferingDTO> testComponentOfferingMapper() {
        if (testComponentOfferingMapper == null) {
            testComponentOfferingMapper = typedMapper(TestComponentOffering.class, TestComponentOfferingDTO.class);
        }
        return testComponentOfferingMapper;
    }

    /** Offerings of one subtype, for any offering list (by organisation, academic session...). */
    public static <E extends Offering> List<E> ofType(List<? extends Offering> offerings, Class<E> type) {
        return offerings.stream().filter(type::isInstance).map(type::cast).collect(Collectors.toList());
    }

    public Optional<CourseOffering> getCourseOffering(String id) {
        return getById(id).filter(CourseOffering.class::isInstance).map(CourseOffering.class::cast);
    }

    public Optional<ProgrammeOffering> getProgrammeOffering(String id) {
        return getById(id).filter(ProgrammeOffering.class::isInstance).map(ProgrammeOffering.class::cast);
    }

    public Optional<ComponentOffering> getLearningComponentOffering(String id) {
        return getById(id).filter(ComponentOffering.class::isInstance).map(ComponentOffering.class::cast);
    }

    public Optional<TestComponentOffering> getTestComponentOffering(String id) {
        return getById(id).filter(TestComponentOffering.class::isInstance).map(TestComponentOffering.class::cast);
    }

    public List<TestComponentOffering> getByTestComponentId(String testComponentId) {
        return testComponentOfferingRepository.findByTestComponent_ComponentId(testComponentId);
    }

    /** Test component offerings of the test components of a course. */
    public List<TestComponentOffering> getTestComponentOfferingsByCourseId(String courseId) {
        return testComponentOfferingRepository.findByTestComponent_Course_CourseId(courseId);
    }

    public List<TestComponentOffering> getTestComponentOfferingsByCourseOfferingId(String courseOfferingId) {
        return testComponentOfferingRepository.findByTestCourseOffering_OfferingId(courseOfferingId);
    }

    public List<Offering> getByOrganisationId(String organisationId) {
        return repository.findByOrganisation_OrganisationId(organisationId);
    }

    public List<Offering> getByAcademicSessionId(String academicSessionId) {
        return repository.findByAcademicSession_AcademicSessionId(academicSessionId);
    }

    public List<ComponentOffering> getByLearningComponentId(String componentId) {
        return componentOfferingRepository.findByComponent_ComponentId(componentId);
    }

    public List<ComponentOffering> getByCourseOfferingId(String courseOfferingId) {
        return componentOfferingRepository.findByCourseOffering_OfferingId(courseOfferingId);
    }

    public OfferingService() {
        super();
        initializeMapper();
    }

    @Override
    public void initializeMapper() {
        super.setMapper(new oeapiDTOMapper<Offering, OfferingDTO>(Offering.class, OfferingDTO.class, null, null));
    }

    @Override
    public Page<Offering> getByPrimaryCode(String code, Pageable pageable) {
        return super.getByPrimaryCode(code, pageable);
    }

    @Override
    public Page<Offering> getAll(Pageable pageable) {
        return super.getAll(pageable);
    }

    @Override
    public Page<Offering> getByField(String field, String value, Pageable pageable) {
        String capitalizedMethodName = "findBy" + field.substring(0, 1).toUpperCase() + field.substring(1);
        return super.findByDynamicMethod(capitalizedMethodName, value, pageable);
    }

    // mejorar pasar a getByField
    public List<CourseOffering> getByCourseId(String id) {
        return repository.findByCourse_CourseId(id);
    }

    public List<ProgrammeOffering> getByProgrammeId(String id) {
        return repository.findByProgramme_ProgrammeId(id);
    }

    @Override
    public Optional<Offering> getById(String id) {
        return super.getById(id);
    }

    @Override
    public List<Offering> getAll() {
        return super.getAll();
    }

    @Override
    public Offering create(Offering object) {

        logger.debug("*>-Offering Create: Revising relations and normalizing attributes...");
        Offering revisedOffering = validateOffering(object);

        return super.create(revisedOffering);

    }

    @Deprecated
    @Override
    public Offering update(Offering object) {
        logger.debug("*>-Offering Update: Revising relations and normalizing attributes...");
        if (object.getOfferingId() == null) {
            throw new oeapiException(HttpStatus.NOT_FOUND, "Error updating Offering: offeringId is missing");
        }

        Offering revisedOffering = validateOffering(object);

        return super.update(revisedOffering);
    }

    @Override
    public Offering update(String id, Offering object) {
        logger.debug("*>-Offering update: Revising relations and normalizing attributes...");
        if ((object.getOfferingId() == null) || (!object.getOfferingId().equalsIgnoreCase(id))) {
            throw new oeapiException(HttpStatus.NOT_FOUND, "Error updating Offering: offeringId on JSON does not match param id or is missing : [" + id + "," + object.getOfferingId() + "]");
        }

        Offering revisedOffering = validateOffering(object);

        return super.update(id, revisedOffering);
    }

    @Override
    public boolean delete(String id) {

        Optional<Offering> offeringExisting = this.getById(id);
        if (!offeringExisting.isPresent()) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Offering not found", "Offering [" + id + "] not found");

        }
        Offering offering = offeringExisting.get();
        logger.debug("*>-Offering Service: Deleting Offering with ID:" + id);

        // Groups stay, without this offering
        for (oeapi.model.Group group : groupRepository.findByOfferings_OfferingId(id)) {
            group.offeringList().removeIf(o -> id.equals(o.getOfferingId()));
            groupRepository.save(group);
        }

        // Test component offerings stay, without course offering
        if (offering instanceof CourseOffering) {
            for (TestComponentOffering test : testComponentOfferingRepository.findByTestCourseOffering_OfferingId(id)) {
                test.setCourseOffering(null);
                testComponentOfferingRepository.save(test);
            }
        }

        // Clear all rest relatons
        offering = this.clearRelations(offering);
        super.delete(id);
        return true;
    }

    public void deleteByCourseId(String courseId) {
        List<CourseOffering> offerings = repository.findByCourse_CourseId(courseId);

        for (CourseOffering offering : offerings) {
            logger.debug("*>-Offering deleteByCourse: Deleting Offering with ID" + offering.getOfferingId());
            this.delete(offering.getOfferingId());
        }
    }

    public void deleteByCourse(Course course) {
        this.deleteByCourseId(course.getCourseId());
    }

    public void deleteByProgrammeId(String programmeId) {
        List<ProgrammeOffering> offerings = repository.findByProgramme_ProgrammeId(programmeId);

        for (ProgrammeOffering offering : offerings) {
            logger.debug("*>-Offering deleteByProgramme: Deleting Offering with ID" + offering.getOfferingId());
            this.delete(offering.getOfferingId());
        }
    }

    public void deleteByProgramme(Programme programme) {
        this.deleteByProgrammeId(programme.getProgrammeId());
    }

    public Offering clearRelations(Offering offering) {

        List<ModeOfDelivery> modeOfDelivery = offering.getModesOfDelivery();
        if (!(modeOfDelivery == null) && !modeOfDelivery.isEmpty()) {
            offering.getModesOfDelivery().clear();
        }

        return offering;

    }

    public Offering checkRelations(Offering offering, boolean mandatoryOrganisation) {

        logger.debug("+(Course) Offering service checkRelations: Organisation...");
        Optional<Organisation> orgExisting = (offering.getOrganisation() != null) ? organisationService.manageRelated(offering.getOrganisation()) : organisationService.getDefault();
        if (orgExisting.isPresent()) {
            logger.debug("++(Course) Offering service checkRelations: Organisation set to: id=" + orgExisting.get().getOrganisationId() + " ShortName: " + orgExisting.get().getShortName());
            offering.setOrganisation(orgExisting.get());
        }

        return offering;
    }

    /* Check relations with other entities and avoid duplicates on JPA automatic save or cascade */
    public Offering normalizeAttributes(Offering offering) {

        logger.debug("Offering service normalize attribs...");

        // Manage array of ModeOfDelivery, check if exists
        if (offering.getModesOfDelivery() != null) {

            logger.debug("Offering service, normalizing: checking array ModeOfDelivery... ");
            List<ModeOfDelivery> deliveries = offering.getModesOfDelivery();
            List<ModeOfDelivery> newModeList = new ArrayList<>();

            deliveries.forEach(delivery -> {
                String name = delivery.getName();
                Optional<ModeOfDelivery> existingMode = modeOfDeliveryRepository.findModeOfDeliveryByName(name);
                ModeOfDelivery newMode;

                if (existingMode.isPresent()) {
                    newModeList.add(existingMode.get());
                    logger.debug("Offering service, normalizing: ModeOfDelivery already exists. Attaching it");
                } else {
                    newMode = new ModeOfDelivery();
                    newMode.setName(name);
                    newModeList.add(modeOfDeliveryRepository.save(newMode));
                }
            });
            offering.setModesOfDelivery(newModeList);
        }

        return offering;
    }

    public Offering validateOffering(Offering object) {

        logger.debug("*>-Offering validate: Revising relations and normalizing attributes...");
        logger.debug("*>--Offering validate: Organisation at START: {}",
                (object.getOrganisation() != null) ? object.getOrganisation().getOrganisationId() : "None");

        // Handle common logic for all types of offerings
        Offering managedOffering = checkRelations(object, defaultAutoCreateOrgIfNotExists);
        Offering revisedOffering = normalizeAttributes(managedOffering);

        // --- Handle specific subtypes ---
        if (revisedOffering instanceof CourseOffering) {
            CourseOffering courseOffering = (CourseOffering) revisedOffering;
            logger.debug("*>-- Detected CourseOffering, applying course-specific logic");

            courseOffering.setOfferingType("course");
            courseOffering.setCourse(((CourseOffering) object).getCourse());

            boolean hasValidCourse = false;

            // CourseOffering should have a parent course to belong to
            if (courseOffering.getCourse() != null) {
                logger.debug("+(Course) Offering service checkRelations: Course...");
                Optional<Course> courseExisting;
                try {
                    courseExisting = courseService.manageRelated(courseOffering.getCourse());
                } catch (Exception ex) {
                    throw new oeapiException(HttpStatus.BAD_REQUEST, "(Offering create )Error revising course in CourseOffering", "Error: " + ex.getLocalizedMessage());
                }
                if (courseExisting.isPresent()) {
                    logger.debug("++(Course) Offering service checkRelations: courseExisting set to: id=" + courseExisting.get().getCourseId() + "Abbreviation: " + courseExisting.get().getAbbreviation());
                    courseOffering.setCourse(courseExisting.get());
                    hasValidCourse = true;
                }
            }

            if (!hasValidCourse) {
                throw new oeapiException(HttpStatus.BAD_REQUEST, "(Course) Offering not created", "The parent course does not exists or invalid! Course :" + courseOffering.getCourse());
            }

            revisedOffering = courseOffering;
        } else if (revisedOffering instanceof ProgrammeOffering) {
            ProgrammeOffering programmeOffering = (ProgrammeOffering) revisedOffering;
            logger.debug("*>-- Detected ProgrammeOffering, applying programme-specific logic");

            programmeOffering.setOfferingType("programme");
            programmeOffering.setProgramme(((ProgrammeOffering) object).getProgramme());

            boolean hasValidProgramme = false;

            if (programmeOffering.getProgramme() != null) {
                logger.debug("+(Programme) Offering service checkRelations: programme...");
                Optional<Programme> progExisting = programmeService.manageRelated(programmeOffering.getProgramme());
                if (progExisting.isPresent()) {
                    logger.debug("++(Course) Offering service checkRelations: programmeOffering set to: id=" + progExisting.get().getProgrammeId() + "Name: " + progExisting.get().getName());
                    programmeOffering.setProgramme(progExisting.get());
                    hasValidProgramme = true;
                }
            }

            if (!hasValidProgramme) {
                throw new oeapiException(HttpStatus.BAD_REQUEST, "(Programme) Offering not created", "The parent programme does not exists or invalid! Programme :" + programmeOffering.getProgramme());
            }

            revisedOffering = programmeOffering;
        } else if (revisedOffering instanceof TestComponentOffering testOffering) {
            testOffering.setOfferingType("test_component");
            TestComponent component = testOffering.getComponent();
            String componentId = component == null ? null : component.getComponentId();
            if (componentId == null) {
                throw new oeapiException(HttpStatus.BAD_REQUEST, "TestComponentOffering not saved", "testComponentId is required");
            }
            testOffering.setComponent(testComponentRepository.findById(componentId).orElseThrow(() -> new oeapiException(
                    HttpStatus.BAD_REQUEST, "TestComponentOffering not saved", "TestComponent [" + componentId + "] not found")));
            if (testOffering.getCourseOffering() != null) {
                String courseOfferingId = testOffering.getCourseOffering().getOfferingId();
                testOffering.setCourseOffering(getCourseOffering(courseOfferingId).orElseThrow(() -> new oeapiException(
                        HttpStatus.BAD_REQUEST, "TestComponentOffering not saved", "CourseOffering [" + courseOfferingId + "] not found")));
            }
            if (testOffering.getRoom() != null) {
                String roomId = testOffering.getRoom().getRoomId();
                testOffering.setRoom(roomRepository.findById(roomId).orElseThrow(() -> new oeapiException(
                        HttpStatus.BAD_REQUEST, "TestComponentOffering not saved", "Room [" + roomId + "] not found")));
            }
            revisedOffering = testOffering;
        }

        logger.debug("*>-Offering Create: Organisation at END: {}",
                (revisedOffering.getOrganisation() != null) ? revisedOffering.getOrganisation().getOrganisationId() : "None");
        logger.debug("*>--Offering Create: Checked and normalized offering {}", revisedOffering);

        return revisedOffering;

    }

    @Override
    public Offering autoGenerateBasicItem(String id) {
        Offering offering = new Offering();
        offering.setOfferingId(id);
        offering.setName(oeapiUtils.defaultName());
        offering.setDescription(oeapiUtils.defaultDescription());
        offering.setAbbreviation("Autogenerated Offering for Id: " + id);
        offering.setPrimaryCode(oeapiUtils.defaultPrimaryCode("identifier", id + "-AutoGenerated"));
        offering.setOfferingType("course");  // ToDo Fine tune this, it could be also programme or component depending on which uses it
        offering.setTeachingLanguages(java.util.List.of("en"));
        offering.setResultExpected(false);
        ArrayList<ModeOfDelivery> modesOfDelivery = new ArrayList<ModeOfDelivery>();
        ModeOfDelivery modeOfDelivery = new ModeOfDelivery();
        modeOfDelivery.setName("situated");
        modesOfDelivery.add(modeOfDelivery);

        offering.setModesOfDelivery(modesOfDelivery);
        offering.setStartDate(LocalDate.MIN);
        offering.setEndDate(LocalDate.MIN);

        return offering;
    }

    @Override
    public Offering autoGenerateBasicItem() {
        return this.autoGenerateBasicItem(UUID.randomUUID().toString() + "-Autogenerated-Offering");
    }
}
