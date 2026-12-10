package oeapi.service;

import java.util.ArrayList;
import java.util.Arrays;

import oeapi.model.Course;
import oeapi.repository.CourseRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import java.util.stream.Collectors;
import jakarta.transaction.Transactional;

import oeapi.controller.oeapiCourseMapper;
import oeapi.model.Component;
import oeapi.model.CourseOffering;

import oeapi.model.ModeOfDelivery;
import oeapi.model.Organisation;
import oeapi.model.Person;
import oeapi.model.Programme;
import oeapi.model.StudyLoad;
import oeapi.model.oeapiFieldsOfStudy;
import oeapi.model.oeapiIdentifierEntry;
import oeapi.oeapiException;
import oeapi.payload.CourseDTO;
import oeapi.repository.ModeOfDeliveryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static oeapi.oeapiUtils.defaultDescription;
import oeapi.repository.ComponentRepository;
import oeapi.repository.OfferingRepository;
import oeapi.repository.oeapiFieldsOfStudyRepository;
import oeapi.repository.oeapiStudyLoadRepository;

@Service
@Transactional
public class CourseService extends oeapiEndpointDTOService<Course, CourseRepository, CourseDTO> implements oeapiRelatedObjServiceInterface<Course>, oeapiRelationalModelInterface<Course> {

    @org.springframework.beans.factory.annotation.Autowired
    private LearningOutcomeService learningOutcomeService;


    Logger logger = LoggerFactory.getLogger(CourseService.class);

    @Autowired
    private OrganisationService organisationService;

    @Autowired
    private oeapi.repository.TestComponentRepository testComponentRepository;

    @Autowired
    private oeapi.repository.GroupRepository groupRepository;

    @Autowired
    private oeapi.repository.TestComponentOfferingRepository testComponentOfferingRepository;

    @Autowired
    private ProgrammeService programmeService;

    @Autowired
    private PersonService personService;

//    @Autowired
//    private OfferingService offeringService;
    
    @Autowired
    private oeapiStudyLoadRepository studyLoadRepository;

    @Autowired
    private ModeOfDeliveryRepository modeOfDeliveryRepository;

    @Autowired
    private oeapiFieldsOfStudyRepository fieldsOfStudyRepository;
    
    @Autowired
    private OfferingRepository offeringRepository;    
    
    @Autowired
    private ComponentRepository componentRepository;      

    @Autowired
    oeapiEnumConversionService enumService;

    public CourseService() {
        super();
        this.initializeMapper();
    }

    @Override
    public void initializeMapper() {
        super.initializeMapper(Course.class, CourseDTO.class, enumService, Arrays.asList("level"));
        super.setMapper(new oeapiCourseMapper(enumService, Arrays.asList("level"), fieldsOfStudyRepository));
    }

    @Override
    public Page<Course> getByPrimaryCode(String code, Pageable pageable) {

        Page<Course> pages = super.getByPrimaryCode(code, pageable);
        return pages;

    }

    @Override
    public List<Course> getAll() {

        List<Course> courses = super.getAll();
        return courses;
    }

    @Override
    public Page<Course> getAll(Pageable pageable) {

        Page<Course> pages = super.getAll(pageable);
        return pages;

    }

    @Override
    public Course update(String id, Course course) {
        logger.debug("CourseService update(id,course): Calling super");
        Optional<Course> courseExisting = this.getById(id);
        if (!courseExisting.isPresent()) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Course not found", "Course [" + id + "] not found");

        }
        // c es el course persistido
        course.setCourseId(id);

        course = checkRelations(course);
        return super.update(normalizeAttributes(course));
    }

    @Override
    public boolean delete(String id) {

        Optional<Course> courseExisting = this.getById(id);
        if (!courseExisting.isPresent()) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Course not found", "Course [" + id + "] not found");

        }
        Course c = courseExisting.get();
        
        // Delete child offerings
        logger.debug("*>-CourseService delete: Deleting Offerings  for Course with ID: "+c.getCourseId()); 
        
        List<CourseOffering> offerings = offeringRepository.findByCourse_CourseId(c.getCourseId());
        
        for (CourseOffering offering : offerings) {
            logger.debug("*>-CourseService delete: Deleting Offering with ID: "+offering.getOfferingId()); 
            
            // disassociate
            for (oeapi.model.Group group : groupRepository.findByOfferings_OfferingId(offering.getOfferingId())) {
                group.offeringList().removeIf(o -> offering.getOfferingId().equals(o.getOfferingId()));
                groupRepository.save(group);
            }
            for (oeapi.model.TestComponentOffering test : testComponentOfferingRepository.findByTestCourseOffering_OfferingId(offering.getOfferingId())) {
                test.setCourseOffering(null);
                testComponentOfferingRepository.save(test);
            }
            offering.setCourse(null);            
            offering.getModesOfDelivery().clear();
            
            offeringRepository.delete(offering); 
        }
        
        // Delete child components
        logger.debug("*>-CourseService delete: Deleting Components  for Course with ID: "+c.getCourseId()); 
        
        List<Component> components = componentRepository.findByCourse_CourseId(c.getCourseId());
        
        for (Component component : components) {
            logger.debug("*>-CourseService delete: Deleting Component with ID: "+component.getComponentId()); 
            
            // disassociate
            component.setCourse(null);            
            component.getModesOfDelivery().clear();
            
            componentRepository.delete(component); 
        }
        
        // Test components stay, without course
        for (oeapi.model.TestComponent test : testComponentRepository.findByCourse_CourseId(c.getCourseId())) {
            test.setCourse(null);
            testComponentRepository.save(test);
        }

        // Clear all rest relatons
        logger.debug("*>-CourseService delete:  Clear course relations for Course with ID:"+c.getCourseId()); 
        this.clearRelations(c);
        super.delete(c);
        return true;
    }

    @Override
    public Optional<Course> getById(String id) {
        return super.getById(id);
    }

    public Course clearRelations(Course course) {

        List<ModeOfDelivery> modeOfDelivery = course.getModesOfDelivery();
        if (!(modeOfDelivery == null) && !modeOfDelivery.isEmpty()) {
            course.getModesOfDelivery().clear();
        }
        List<Programme> programmes = course.getProgrammes();
        if (!programmes.isEmpty()) {
            course.getProgrammes().clear();
        }

        course.getCoordinators().clear();
        course.setStudyLoad(null);

        return course;

    }

    public Course checkRelations(Course course) {

        try {
            logger.debug("+CourseService checkRelations: programmeList..");
            List<Programme> programmeList = (course.getProgrammes() != null) ? course.getProgrammes() : new ArrayList<>();
            List<Programme> relatedProgrammes = programmeService.manageRelated(programmeList);
            course.setProgrammes(relatedProgrammes);

            logger.debug("+CourseService checkRelations: Organisation...");
            Optional<Organisation> orgExisting = (course.getOrganisation() != null) ? organisationService.manageRelated(course.getOrganisation()) : organisationService.getDefault();
            if (orgExisting.isPresent()) {
                logger.debug("++CourseService checkRelations: Organisation set to: id=" + orgExisting.get().getOrganisationId() + " ShortName: " + orgExisting.get().getShortName());
                course.setOrganisation(orgExisting.get());
            }

            logger.debug("+CourseService checkRelations: Coordinators personList...");
            List<Person> personList = (course.getCoordinators() != null) ? course.getCoordinators() : new ArrayList<>();
            List<Person> relatedPersons = personService.manageRelated(personList);
            course.setCoordinators(relatedPersons);

        } catch (oeapiException ooapiEx) {
            logger.debug("ooapiException creating course: " + ooapiEx.getTitle() + " -> " + ooapiEx.getDetail());
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Course not created", ooapiEx.getTitle() + " -> " + ooapiEx.getDetail());
        } catch (Exception exc) {
            logger.debug("Unexpected general exception creating course:" + exc.getLocalizedMessage());
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Course not created", "Unexpected general exception creating course: " + exc.getLocalizedMessage());
        }

        return course;

    }

    @Override
    public Course create(Course course) {
        
        logger.debug("*>-CourseService Crete(course): Revising relations and normalizing attributes...");
        logger.debug("*>-CourseService Crete(course): Organisation at START: " + ((course.getOrganisation() != null) ? course.getOrganisation().getOrganisationId() : "None"));        
        Course managedCourse = checkRelations(course);
        Course normalizedCourse = normalizeAttributes(managedCourse);
        logger.debug("*>-CourseService Crete(course): Organisation at END:" + ((course.getOrganisation() != null) ? course.getOrganisation().getOrganisationId() : "None"));
        logger.debug("*>-CourseService Crete(course): Calling super");
        return super.create(normalizedCourse);
    }

    @Override
    public Course update(Course course) {
        logger.debug("CourseService update(course): Calling super");
        Course managedCourse = checkRelations(course);
        Course normalizedCourse = normalizeAttributes(managedCourse);
        return super.update(normalizedCourse);

    }

    // Method related to RequestDTOtoEntity TODO used? => remove it
    public List<Programme> getProgrammes(List<String> programmes) {
        List<Programme> newProgrammeList = new ArrayList<>();

        for (String programmeId : programmes) {
            Optional<Programme> progExisting = programmeService.getById(programmeId);
            if (!progExisting.isPresent()) {
                throw new oeapiException(HttpStatus.BAD_REQUEST, "Check list of programmes. Programme not found", "Programme [" + programmeId + "] not found");
            }
            newProgrammeList.add(progExisting.get());
        }
        return newProgrammeList;

    }

    @Override
    public Page<Course> getByField(String capitalizedMethodName, String value, Pageable pageable) {
        logger.debug("Capigalized Methdod: " + capitalizedMethodName);
        if (capitalizedMethodName == "fieldsOfStudy") {
            Optional<oeapiFieldsOfStudy> fos = Optional.empty();
            fos = fieldsOfStudyRepository.findByTxtEnAndLevel(value, Long.parseLong("1"));
            if (fos.isPresent()) {
                return repository.findByFieldsOfStudyId(fos.get().getFieldsOfStudyId(), pageable);
            } else {
                return null;
            }
        } else {
            return super.getByField(capitalizedMethodName, value, pageable); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        }
    }

    public List<Course> findByProgramme(String code) {

        return ((List<Course>) repository.findAll()).stream()
                .filter(course -> course.getProgrammes() != null && course.getProgrammes().contains(code))
                .collect(Collectors.toList());
    }

    public List<Course> getCoursesByProgrammeId(String programme) {

        return repository.findByProgrammes_ProgrammeId(programme);
    }

    public Page<CourseDTO> getByOrganisationId(String id, Pageable pageable) {

        return this.toDTOPages(repository.findByOrganisation_OrganisationId(id, pageable));

    }

    public Page<CourseDTO> getByOrganisationId(String id, Map.Entry<String, String> filter, Pageable pageable) {

        String sufixMethod = "Organisation_OrganisationId";
        return this.toDTOPages(super.findByDynamicMethod(sufixMethod, id, filter, pageable));

    }

    public List<Course> getCoursesByModeOfDeliveryName(String modelOfdeliveryName) {
        return repository.findByModesOfDelivery_Name(modelOfdeliveryName);
    }

    /* Check relations with other entities and avoid duplicates on JPA automatic save or cascade */
    public Course normalizeAttributes(Course course) {

        // OEAPI v6 learning outcomes: resolve learningOutcomeIds, turn v5 texts into resources
        learningOutcomeService.link(course, course.getCourseId() == null ? null : getById(course.getCourseId()).orElse(null));

        logger.debug("Course service normalize studyLoad and modeOfDeliveries...");

        // Check studyLoad actually is optional
        if (course.getStudyLoad() != null) {
            Optional<StudyLoad> existingStudyLoad = studyLoadRepository.findByStudyLoadUnitAndValue(course.getStudyLoad().getStudyLoadUnit(), course.getStudyLoad().getValue());

            // If exists, attaches it
            if (existingStudyLoad.isPresent()) {
                course.setStudyLoad(existingStudyLoad.get());
                logger.debug("Course service, normalizing: studyLoads exists. Attaching it");
            }
        }

        // Manage array of ModeOfDelivery, check if exists
        if (course.getModesOfDelivery() != null) {

            logger.debug("Course service, normalizing: checking array ModeOfDelivery... ");
            List<ModeOfDelivery> deliveries = course.getModesOfDelivery();
            List<ModeOfDelivery> newModeList = new ArrayList<>();

            deliveries.forEach(delivery -> {
                String name = delivery.getName();
                Optional<ModeOfDelivery> existingMode = modeOfDeliveryRepository.findModeOfDeliveryByName(name);
                ModeOfDelivery newMode;

                if (existingMode.isPresent()) {
                    newModeList.add(existingMode.get());
                    logger.debug("Course service, normalizing: ModeOfDelivery already exists. Attaching it");
                } else {
                    newMode = new ModeOfDelivery();
                    newMode.setName(name);
                    newModeList.add(modeOfDeliveryRepository.save(newMode));
                }
            });
            course.setModesOfDelivery(newModeList);
        }

        return course;
    }

    @Override
    public Course autoGenerateBasicItem(String CourseId) {

        Course newCourse = new Course(CourseId);
        newCourse.setPrimaryCode(new oeapiIdentifierEntry("identifier", CourseId + "-AutoGenerated"));
        newCourse.setTeachingLanguages(java.util.List.of("en"));

        newCourse.setName(defaultDescription("en-GB", "Autogenerated Course for Id " + CourseId));
        newCourse.setDescription(defaultDescription("en-GB", "This an autogenerated course for Id " + CourseId));
        newCourse.setAbbreviation("Autogen-Course-" + CourseId);

        // Persist or not? Let the caller decide
        // this.create(newCourse);
        return newCourse;

    }

    @Override
    public Course autoGenerateBasicItem() {

        return this.autoGenerateBasicItem(UUID.randomUUID().toString() + "-Autogenerated-Course");

    }
}
