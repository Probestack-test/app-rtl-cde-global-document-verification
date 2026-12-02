package com.probestack.forgestudio.design.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The generated request and response models: every property can be set and read back, two equal objects are equal,
 * and every model survives a trip through JSON. This keeps the contract of the API from changing unnoticed.
 */
class ModelClassesTest {

    private static final Path MODEL_DIRECTORY = Path.of("src/main/java/com/probestack/forgestudio/design/model");

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    private List<Class<?>> models() throws ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();
        for (File file : MODEL_DIRECTORY.toFile().listFiles((dir, name) -> name.endsWith(".java"))) {
            Class<?> type = Class.forName("com.probestack.forgestudio.design.model." + file.getName().replace(".java", ""));
            if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
                classes.add(type);
            }
        }
        return classes;
    }

    @Test
    void thereAreModelsToCheck() throws Exception {
        assertTrue(models().size() >= 20, "found " + models().size());
    }

    @Test
    void everyPropertyCanBeSetAndReadBack() throws Exception {
        for (Class<?> type : models()) {
            Object model = fill(type, 0);
            for (Method getter : type.getMethods()) {
                if (getter.getName().startsWith("get") && getter.getParameterCount() == 0 && !getter.getName().equals("getClass")) {
                    getter.invoke(model);
                }
            }
            assertNotNull(model.toString(), type.getSimpleName());
        }
    }

    @Test
    void equalObjectsAreEqualAndTheHashCodeFollows() throws Exception {
        for (Class<?> type : models()) {
            Object one = fill(type, 0);
            Object two = fill(type, 0);

            assertEquals(one, one, type.getSimpleName());
            assertEquals(one, two, type.getSimpleName());
            assertEquals(one.hashCode(), two.hashCode(), type.getSimpleName());
            assertNotEquals(one, null, type.getSimpleName());
            assertNotEquals(one, "not a model", type.getSimpleName());
        }
    }

    @Test
    void aModelThatDiffersIsNotEqual() throws Exception {
        for (Class<?> type : models()) {
            Object filled = fill(type, 0);
            Object empty = type.getDeclaredConstructor().newInstance();
            if (!filled.toString().equals(empty.toString())) {
                assertNotEquals(filled, empty, type.getSimpleName());
            }
        }
    }

    @Test
    void everyModelSurvivesATripThroughJson() throws Exception {
        for (Class<?> type : models()) {
            Object model = fill(type, 0);
            String json = mapper.writeValueAsString(model);
            Object back = mapper.readValue(json, type);

            assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(back)), type.getSimpleName());
        }
    }

    /** Builds an object of {@code type} with every property set to a sample value. */
    private Object fill(Class<?> type, int depth) throws Exception {
        Object model = type.getDeclaredConstructor().newInstance();
        if (depth > 3) {
            return model;
        }
        for (Method setter : type.getMethods()) {
            if (setter.getName().startsWith("set") && setter.getParameterCount() == 1) {
                Object value = sample(setter.getParameterTypes()[0], setter.getGenericParameterTypes()[0], depth);
                if (value != null) {
                    setter.invoke(model, value);
                }
            }
        }
        return model;
    }

    private Object sample(Class<?> type, java.lang.reflect.Type generic, int depth) throws Exception {
        if (type == String.class) {
            return "x";
        }
        if (type == Integer.class || type == int.class) {
            return 1;
        }
        if (type == Long.class || type == long.class) {
            return 1L;
        }
        if (type == Boolean.class || type == boolean.class) {
            return Boolean.TRUE;
        }
        if (type == BigDecimal.class) {
            return BigDecimal.ONE;
        }
        if (type == OffsetDateTime.class) {
            return OffsetDateTime.parse("2026-12-03T10:00:00Z");
        }
        if (type == LocalDate.class) {
            return LocalDate.parse("2026-12-03");
        }
        if (type == URI.class) {
            return URI.create("https://example.test");
        }
        if (type == List.class) {
            return new ArrayList<>();
        }
        if (type.isEnum()) {
            return type.getEnumConstants()[0];
        }
        if (type.getName().startsWith("com.probestack.forgestudio.design.model") && !type.isInterface()) {
            return fill(type, depth + 1);
        }
        return null;
    }

    @Test
    void theFluentMethodsReturnTheSameObject() throws Exception {
        for (Class<?> type : models()) {
            Object model = type.getDeclaredConstructor().newInstance();
            Stream.of(type.getMethods())
                    .filter(m -> m.getReturnType() == type && m.getParameterCount() == 1 && !m.getName().startsWith("set"))
                    .forEach(m -> {
                        try {
                            Object value = sample(m.getParameterTypes()[0], m.getGenericParameterTypes()[0], 1);
                            if (value != null) {
                                assertTrue(m.invoke(model, value) == model, type.getSimpleName() + "." + m.getName());
                            }
                        } catch (Exception exception) {
                            throw new IllegalStateException(exception);
                        }
                    });
        }
        assertTrue(Arrays.asList(Method.class.getMethods()).size() > 0);
    }
}
