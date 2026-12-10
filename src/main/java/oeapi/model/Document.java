package oeapi.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;

import oeapi.validation.ValidEnumYaml;

/**
 * OEAPI v6 Document: a reference to a file that belongs to a test component
 * offering or to an attempt (assignment, test made, report...).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Document extends oeapiEquals implements Serializable {

    private String documentId;

    @ValidEnumYaml(yamlfile = "documentType.yml")
    private String documentType;

    private String documentName;

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }
}
