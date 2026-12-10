package oeapi.converter;

import static oeapi.oeapiUtils.ooapiObjectMapper;

import java.util.List;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import tools.jackson.core.type.TypeReference;

/** Stores a list of strings as a JSON array, so values may contain commas. */
@Converter
public class oeapiStringListJsonConverter implements AttributeConverter<List<String>, String> {

    @Override
    public String convertToDatabaseColumn(List<String> values) {
        return values == null || values.isEmpty() ? null : ooapiObjectMapper().writeValueAsString(values);
    }

    @Override
    public List<String> convertToEntityAttribute(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        return ooapiObjectMapper().readValue(json, new TypeReference<List<String>>() { });
    }
}
