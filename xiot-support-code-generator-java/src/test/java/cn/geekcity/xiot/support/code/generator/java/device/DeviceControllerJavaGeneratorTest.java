package cn.geekcity.xiot.support.code.generator.java.device;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.java.device.controller.DeviceControllerJavaGenerator;
import io.vertx.core.json.JsonObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DeviceControllerJavaGeneratorTest {

    static Path specDir;

    @BeforeAll
    static void setup() throws IOException {
        specDir = Paths.get("..", "resources", "spec", "instance", "device").normalize();
        assertTrue(Files.isDirectory(specDir), "Spec directory not found: " + specDir.toAbsolutePath());
    }

    static Stream<Arguments> validSpecInstances() throws IOException {
        List<Arguments> args = new ArrayList<>();
        try (Stream<Path> files = Files.walk(specDir)) {
            files.filter(f -> f.toString().endsWith(".json")).forEach(f -> {
                try {
                    DeviceInstance instance = DeviceInstanceCodec.decode(
                            new JsonObject(new String(Files.readAllBytes(f))));
                    if (instance.type().organization() != null && instance.type().model() != null) {
                        args.add(Arguments.of(f.getFileName().toString(), instance));
                    }
                } catch (Exception ignored) {
                }
            });
        }
        return args.stream();
    }

    static class TestControllerGenerator extends DeviceControllerJavaGenerator {
        final Map<String, String> generatedFiles = new LinkedHashMap<>();
        final Path baseOutput = Paths.get("build", "generated-test", "java", "controller");

        @Override
        public String parentDir() {
            return "";
        }

        @Override
        public String mkdir(String log, String... folders) {
            String path = String.join("/", folders);
            try {
                Files.createDirectories(baseOutput.resolve(path));
            } catch (IOException e) {
                // ignore
            }
            return path;
        }

        @Override
        public boolean mkdirIfNecessary(String folder) {
            try {
                Files.createDirectories(baseOutput.resolve(folder));
                return true;
            } catch (IOException e) {
                return false;
            }
        }

        @Override
        public void write(String folder, String name, String ext, String content) {
            generatedFiles.put(folder + "/" + name + ext, content);
            try {
                Path output = baseOutput.resolve(folder).resolve(name + ext);
                Files.createDirectories(output.getParent());
                Files.write(output, content.getBytes());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validSpecInstances")
    void testGenerate(String urn, DeviceInstance instance) throws Exception {
        TestControllerGenerator gen = new TestControllerGenerator();
        DeviceClazz clazz = gen.createFiles(instance);

        assertNotNull(clazz);
        assertFalse(gen.generatedFiles.isEmpty(), "Should generate at least one file for " + instance.type());

        String deviceClass = clazz.name();

        // Device model file
        String deviceFile = gen.generatedFiles.keySet().stream()
                .filter(k -> k.endsWith("/" + deviceClass + ".java"))
                .findFirst().orElse(null);
        assertNotNull(deviceFile, "Device model file not generated for " + deviceClass);

        String deviceContent = gen.generatedFiles.get(deviceFile);
        assertTrue(deviceContent.contains("extends DeviceController"),
                "Device class should extend DeviceController");
        assertTrue(deviceContent.contains("static final String TYPE"),
                "Device class should have TYPE constant");
        assertTrue(deviceContent.contains(instance.type().toString()),
                "Device class should reference device type URN");

        // Service files
        long serviceCount = gen.generatedFiles.keySet().stream()
                .filter(k -> k.endsWith(".java"))
                .filter(k -> !k.endsWith("/" + deviceClass + ".java"))
                .filter(k -> !k.contains("/properties/"))
                .filter(k -> !k.contains("/actions/"))
                .filter(k -> !k.contains("/events/"))
                .count();
        assertTrue(serviceCount >= 1, "Should generate service classes, got " + serviceCount);

        gen.generatedFiles.forEach((path, content) -> {
            if (content.contains("extends ServiceController")) {
                assertTrue(content.contains("static final int IID"),
                        "Service should have IID constant:\n" + path);
                assertTrue(content.contains("static final String TYPE"),
                        "Service should have TYPE constant:\n" + path);
            }
        });

        // Property files
        gen.generatedFiles.forEach((path, content) -> {
            if (content.contains("extends PropertyController")) {
                assertTrue(content.contains("static final int IID"),
                        "Property should have IID constant");
                assertTrue(content.contains("static final String TYPE"),
                        "Property should have TYPE constant");
                assertTrue(content.contains("new Access("),
                        "Property should create Access object");
            }
        });
    }

    @ParameterizedTest(name = "[{index}] {0} constraints")
    @MethodSource("validSpecInstances")
    void testConstraintGeneration(String urn, DeviceInstance instance) throws Exception {
        TestControllerGenerator gen = new TestControllerGenerator();
        gen.createFiles(instance);

        // Each generated property file should compile valid constraint code
        gen.generatedFiles.forEach((path, content) -> {
            if (content.contains("extends PropertyController")) {
                // If it has constraint code, it must be syntactically valid
                if (content.contains("ValueRange")) {
                    assertTrue(content.contains("constraintValue(new ValueRange<>"),
                            "ValueRange should be constructed correctly:\n" + path);
                }
                if (content.contains("ValueList")) {
                    assertTrue(content.contains("constraintValue(new ValueList<>"),
                            "ValueList should be constructed correctly:\n" + path);
                }
            }
        });
    }
}
