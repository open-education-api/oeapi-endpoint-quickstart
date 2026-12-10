package oeapi.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import oeapi.controller.requestparameters.oeapiAssociationRequestParam;
import oeapi.model.TestComponentOffering;
import oeapi.payload.TestComponentOfferingDTO;
import oeapi.service.OfferingAssociationService;

/**
 * OEAPI v6 /test-component-offerings.
 */
@RestController
@RequestMapping("/test-component-offerings")
public class TestComponentOfferingController extends oeapiTypedOfferingController<TestComponentOffering, TestComponentOfferingDTO> {

    @Autowired
    private OfferingAssociationService associationService;

    @Override
    protected String typeName() {
        return "TestComponentOffering";
    }

    @Override
    protected Optional<TestComponentOffering> find(String id) {
        return offeringService.getTestComponentOffering(id);
    }

    @Override
    protected oeapiDTOMapper<TestComponentOffering, TestComponentOfferingDTO> mapper() {
        return offeringService.testComponentOfferingMapper();
    }

    @GetMapping(value = "/{id}/test-component-offering-associations", produces = "application/json")
    public ResponseEntity<?> getAssociations(@PathVariable String id, @ModelAttribute oeapiAssociationRequestParam requestParam) {
        find(id).orElseThrow(() -> notFound(id));
        return oeapiOfferingLists.page(requestParam,
                oeapiTypedAssociationController.listForOffering(associationService, id, requestParam));
    }
}
