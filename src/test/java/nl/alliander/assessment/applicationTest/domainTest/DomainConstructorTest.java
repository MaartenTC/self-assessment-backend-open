package nl.alliander.assessment.applicationTest.domainTest;

import nl.alliander.assessment.business.domain.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

class DomainConstructorTest {
    static Stream<Arguments> provideDomainObjects() {
        return Stream.of(
                Arguments.of(Application.class),
                Arguments.of(Assessment.class),
                Arguments.of(Finding.class),
                Arguments.of(Measurement.class),
                Arguments.of(Norm.class),
                Arguments.of(Risk.class),
                Arguments.of(Team.class)
        );
    }

    @ParameterizedTest
    @MethodSource("provideDomainObjects")
    void test(Class<?> domainObject) {
        BaseConstructor<?> baseConstructor = new BaseConstructor<>(domainObject);
        baseConstructor.testConstructor();
    }
}
