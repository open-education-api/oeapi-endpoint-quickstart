package oeapi.controller;

import java.util.Arrays;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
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

import oeapi.controller.requestparameters.oeapiOfferingRequestParam;
import oeapi.controller.requestparameters.oeapiRequestParam;
import oeapi.model.TestComponent;
import oeapi.oeapiException;
import oeapi.oeapiObjectsValidator;
import oeapi.payload.TestComponentDTO;
import oeapi.service.OfferingService;
import oeapi.service.TestComponentService;
import tools.jackson.core.JacksonException;

/**
 * OEAPI v6 /test-components. GET and PUT are the operations of the
 * specification; POST and DELETE are implementation specific extensions.
 */
@RestController
@RequestMapping("/test-components")
public class TestComponentController extends oeapiDTOController<TestComponent, TestComponentDTO>
        implements oeapiDTOControllerInterface<TestComponent, TestComponentDTO> {

    @Autowired
    private oeapiObjectsValidator validator;

    @Autowired
    private TestComponentService service;

    @Autowired
    private OfferingService offeringService;

    @GetMapping(produces = "application/json")
    public ResponseEntity<?> getAll(@ModelAttribute oeapiRequestParam requestParam) {
        return super.getAll(requestParam.toPageable(Arrays.asList("componentId", "name")), service);
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<?> get(@PathVariable String id, @RequestParam(required = false) String expand) throws JacksonException {
        service.getById(id).orElseThrow(() -> notFound(id));
        return super.get(id, expand, service);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Override
    public ResponseEntity<?> updateFromDTO(@PathVariable("id") String componentId, @Valid @RequestBody TestComponentDTO dto) {
        dto.setComponentId(componentId);
        Errors errors = new BeanPropertyBindingResult(dto, "testComponent");
        validator.validate(dto, errors);
        if (errors.hasErrors()) {
            throw new oeapiException(HttpStatus.BAD_REQUEST, "Error saving test component at validate: " + errors.getAllErrors());
        }
        return super.createOrUpdate(componentId, dto, service);
    }

    @PostMapping(produces = "application/json")
    @Override
    public ResponseEntity<?> createFromDTO(@Valid @RequestBody TestComponentDTO dto) {
        return super.createDTO(dto, service);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        service.getById(id).orElseThrow(() -> notFound(id));
        if (!offeringService.getByTestComponentId(id).isEmpty()) {
            throw new oeapiException(HttpStatus.CONFLICT, "TestComponent in use",
                    "TestComponent [" + id + "] still has test component offerings");
        }
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/{id}/test-component-offerings", produces = "application/json")
    public ResponseEntity<?> getOfferings(@PathVariable String id, @ModelAttribute oeapiOfferingRequestParam requestParam) {
        service.getById(id).orElseThrow(() -> notFound(id));
        return oeapiOfferingLists.page(requestParam,
                offeringService.testComponentOfferingMapper().toDTOList(offeringService.getByTestComponentId(id)));
    }

    private oeapiException notFound(String id) {
        return new oeapiException(HttpStatus.NOT_FOUND, "TestComponent not found", "There is no TestComponent with Id: " + id);
    }
}
