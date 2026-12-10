package oeapi.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.Objects;

import oeapi.controller.requestparameters.oeapiComponentRequestParam;
import oeapi.controller.requestparameters.oeapiCourseRequestParam;
import oeapi.controller.requestparameters.oeapiOfferingRequestParam;
import oeapi.model.Component;
import oeapi.model.Course;
import oeapi.model.CourseOffering;
import oeapi.model.Offering;
import oeapi.oeapiException;
import oeapi.oeapiObjectsValidator;
import oeapi.payload.ComponentDTO;
import oeapi.payload.CourseDTO;
import oeapi.payload.CourseOfferingDTO;
import oeapi.service.ComponentService;
import oeapi.service.CourseService;
import oeapi.service.OfferingService;
import oeapi.service.oeapiEnumConversionService;

import tools.jackson.core.JacksonException;

/**
 * The type Courses controller.
 *
 * @author Carlos Alonso - losalo@unavarra.es
 */
@RestController
@RequestMapping("/courses")
public class CourseController extends oeapiDTOController<Course, CourseDTO> implements oeapiDTOControllerInterface<Course, CourseDTO> {

    Logger logger = LoggerFactory.getLogger(CourseController.class);

    @Autowired
    private oeapiObjectsValidator validator;

    @Autowired
    private CourseService courseService;

    @Autowired
    private oeapiEnumConversionService enumService;

    @Autowired
    private OfferingService offeringService;

    @Autowired
    private ComponentService componentService;

    @Value("${ooapi.config.autoCreateOfferingIfNotExists:false}")
    private boolean defaultAutoCreateOfferingIfNotExists;

    @GetMapping
    public ResponseEntity<?> getAll(@ModelAttribute oeapiCourseRequestParam requestParam) {
        Map.Entry<String, String> filter = requestParam.getFilter();                  

        Pageable pageable = requestParam.toPageable();
        logger.debug("Using toPageable on courses getAll. (page,size): ("+pageable.getPageNumber()+","+pageable.getPageSize()+")");
        
        return super.getAll(filter, pageable, courseService);
    }

    @GetMapping(value = "/{id}", produces = "application/json")

    public ResponseEntity<?> get(@PathVariable String id, @RequestParam(required = false) String expand)
            throws JacksonException {
        return super.get(id, expand, courseService);
    }

    @GetMapping(value = "/{id}/course-offerings")
    public ResponseEntity<?> getOfferings(@PathVariable String id, @ModelAttribute oeapiOfferingRequestParam requestParam) {

        Optional<Course> existing = courseService.getById(id);
        if (!existing.isPresent()) {
            // return super.NotFound(id);
            throw new oeapiException(HttpStatus.NOT_FOUND, "There are no course-offerings for Id: " + id);            
        }
        List<CourseOffering> courseOfferings = offeringService.getByCourseId(id);

        // If there is no CourseOffering and Autocreate is on, return a basic autogen offering
        if (courseOfferings.isEmpty()) {
            List<Offering> offerings = new ArrayList<>();
            if (defaultAutoCreateOfferingIfNotExists) {
                offerings.add(offeringService.autoGenerateBasicItem(id));
            }
            return super.getResponse(requestParam, offerings);
        }
        oeapiDTOMapper<CourseOffering, CourseOfferingDTO> mapper = offeringService.courseOfferingMapper();

        List<CourseOfferingDTO> dtos = mapper.toDTOList(courseOfferings);
        Pageable pageable = requestParam.toPageable();
        logger.debug("Using toPageable on course/{id}/offering. (page,size): ("+pageable.getPageNumber()+","+pageable.getPageSize()+")");
        oeapiResponse<CourseOfferingDTO> response = new oeapiResponse<CourseOfferingDTO>(dtos, pageable);

        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    @GetMapping(value = "/{id}/learning-components")
    public ResponseEntity<?> getComponents(@PathVariable String id, @ModelAttribute oeapiComponentRequestParam requestParam) {

        Map.Entry<String, String> filter = requestParam.getFilter();
        Optional<Course> existing = courseService.getById(id);
        if (!existing.isPresent()) {
            // return super.NotFound(id);
           throw new oeapiException(HttpStatus.NOT_FOUND, "There are no learning-components for Id: " + id);            
        }
        
        Pageable pageable = requestParam.toPageable();
        logger.debug("Using toPageable on course/{id}/Components. (page,size): ("+pageable.getPageNumber()+","+pageable.getPageSize()+")");        
        
        Page<ComponentDTO> components = componentService.toDTOPages(componentService.getByCourseId(id, filter, pageable));
        // Temporal
        //
        if (!components.hasContent()) {
            List<Component> defComponents = new ArrayList<>();
            defComponents.add(componentService.autoGenerateBasicItem(id));
            return super.getResponse(requestParam, defComponents);
        } else {
            return super.getResponse(components);
        }

    }

    @org.springframework.beans.factory.annotation.Autowired
    private oeapi.service.TestComponentService testComponentService;

    @GetMapping(value = "/{id}/test-components", produces = "application/json")
    public ResponseEntity<?> getTestComponents(@PathVariable String id, @ModelAttribute oeapi.controller.requestparameters.oeapiRequestParam requestParam) {
        if (courseService.getById(id).isEmpty()) {
            throw new oeapiException(HttpStatus.NOT_FOUND, "Course not found", "There is no Course with Id: " + id);
        }
        return super.getResponse(testComponentService.toDTOPages(testComponentService.getByCourseId(id, requestParam.toPageable())));
    }

    @GetMapping(value = "/{id}/test-component-offerings", produces = "application/json")
    public ResponseEntity<?> getTestComponentOfferings(@PathVariable String id, @ModelAttribute oeapiOfferingRequestParam requestParam) {
        if (courseService.getById(id).isEmpty()) {
            throw new oeapiException(HttpStatus.NOT_FOUND, "Course not found", "There is no Course with Id: " + id);
        }
        return oeapiOfferingLists.page(requestParam,
                offeringService.testComponentOfferingMapper().toDTOList(offeringService.getTestComponentOfferingsByCourseId(id)));
    }

    @PostMapping(produces = "application/json")
    @Override
    public ResponseEntity<?> createFromDTO(@Valid @RequestBody CourseDTO o) {

        return super.createDTO(o, courseService);

    }

    @PutMapping(value = "/{courseId}", produces = "application/json")
    @Override
    public ResponseEntity<?> updateFromDTO(@PathVariable String courseId, @Valid @RequestBody CourseDTO dto) {

        dto.setCourseId(courseId);
        Errors errors = new BeanPropertyBindingResult(dto, "course");
        validator.validate(dto, errors);
        if (errors.hasErrors()) {
            throw new oeapiException(HttpStatus.NOT_FOUND, "Error creating Course at validate: " + errors.getAllErrors());
        }

        return super.createOrUpdate(courseId, dto, courseService);
    }

    @PostMapping(value = {"/loadbyjson"}, produces = "application/json")
    public ResponseEntity<String> createByCoursesJSON(@RequestBody List<CourseDTO> items) {
        return super.createByJSON(items, courseService);
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<?> deleteCourse(@PathVariable String courseId) {

        Optional<Course> existing = courseService.getById(courseId);

        if (existing.isPresent()) {
            courseService.delete(courseId);  // delete course in service will take care of deleting all related objects
            return ResponseEntity.ok().build();
        } else {
           throw new oeapiException(HttpStatus.NOT_FOUND, "Error deleteCourse with Id: " + courseId);
        }
    }
}
