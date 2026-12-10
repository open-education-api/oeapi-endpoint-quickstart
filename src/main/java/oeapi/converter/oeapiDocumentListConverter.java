package oeapi.converter;

import static oeapi.oeapiUtils.ooapiObjectMapper;

import java.util.List;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import tools.jackson.core.type.TypeReference;

import oeapi.model.Document;

/** Stores a list of OEAPI v6 Documents as JSON text. */
@Converter
public class oeapiDocumentListConverter implements AttributeConverter<List<Document>, String> {

    @Override
    public String convertToDatabaseColumn(List<Document> documents) {
        return documents == null || documents.isEmpty() ? null : ooapiObjectMapper().writeValueAsString(documents);
    }

    @Override
    public List<Document> convertToEntityAttribute(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        return ooapiObjectMapper().readValue(json, new TypeReference<List<Document>>() { });
    }
}
