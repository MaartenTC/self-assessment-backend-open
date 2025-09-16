package nl.alliander.assessment.global;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// https://github.com/jacoco/jacoco/pull/822
// https://www.baeldung.com/jacoco-report-exclude
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Generated {
}
