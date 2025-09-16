package nl.alliander.assessment.applicationTest.domainTest;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Parameter;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BaseConstructor<T> {
    /**
     * https://chatgpt.com/c/67ebb2be-b690-800b-ac7c-9499851f9b27
     * https://chatgpt.com/c/67ebcb75-244c-800b-b5d1-9a4dca5a08fc
     */
    private final Class<T> clazz;

    // Constructor to pass in the class of the domain object you want to test
    public BaseConstructor(Class<T> clazz) {
        this.clazz = clazz;
    }

    void testConstructor() {
        // Get all constructors of the class
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();

        for (Constructor<?> constructor : constructors) {
            try {
                // If the constructor is accessible, make it accessible
                constructor.setAccessible(true);

                // Prepare parameters based on constructor's parameter types
                Object[] parameters = new Object[constructor.getParameterCount()];
                Parameter[] parametersInfo = constructor.getParameters();

                for (int i = 0; i < parameters.length; i++) {
                    Class<?> paramType = parametersInfo[i].getType();

                    // Dynamically determine appropriate values for different types
                    parameters[i] = getDefaultValueForType(paramType);
                }

                // Invoke the constructor with the prepared parameters
                Object instance = constructor.newInstance(parameters);

                // Perform any checks on the instance if needed, e.g., verify no exceptions were thrown
                assertNotNull(instance, "Instance created by constructor should not be null");

            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                // If any exception is thrown, fail the test
                fail("Constructor failed: " + constructor.toString(), e);
            }
        }
    }

    private Object getDefaultValueForType(Class<?> type) {
        if (type == String.class) {
            return "Test"; // Default for String
        } else if (type == int.class || type == Integer.class) {
            return 0; // Default for int and Integer
        } else if (type == double.class || type == Double.class) {
            return 0.0; // Default for double and Double
        } else if (type == boolean.class || type == Boolean.class) {
            return false; // Default for boolean and Boolean
        } else if (type == long.class || type == Long.class) {
            return 0L; // Default for long and Long
        } else if (type == float.class || type == Float.class) {
            return 0.0f; // Default for float and Float
        } else if (type == char.class || type == Character.class) {
            return 'a'; // Default for char and Character
        } else if (type == Object.class) {
            return new Object(); // Default for generic objects
        } else {
            // If unknown, return null (could be adjusted based on test requirements)
            return null;
        }
    }
}
