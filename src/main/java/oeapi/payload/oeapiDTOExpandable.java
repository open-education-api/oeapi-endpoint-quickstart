package oeapi.payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)

/**
 * Mark DTO field as expandable.  This field should be declared public
 * and a setting should be declared.
 *
 * value: the JSON property that holds the expanded object, when it differs
 * from the field name (the field is named after the expand value, e.g.
 * test_component expands into "component" on a test component offering).
 */
public @interface oeapiDTOExpandable {
    String value() default "";
}
