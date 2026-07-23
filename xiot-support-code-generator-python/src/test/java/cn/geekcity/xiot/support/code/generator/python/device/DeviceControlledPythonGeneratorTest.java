package cn.geekcity.xiot.support.code.generator.python.device;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.python.device.controlled.DeviceControlledPythonGenerator;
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

class DeviceControlledPythonGeneratorTest {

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

    static class TestControlledGenerator extends DeviceControlledPythonGenerator {
        final Map<String, String> generatedFiles = new LinkedHashMap<>();
        final Path baseOutput = Paths.get("build", "generated-test", "python", "controlled");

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
        TestControlledGenerator gen = new TestControlledGenerator();
        DeviceClazz clazz = gen.createFiles(instance);

        assertNotNull(clazz);
        assertFalse(gen.generatedFiles.isEmpty(), "Should generate at least one file for " + instance.type());

        String deviceClass = clazz.name();

        // Device model file
        String deviceFile = gen.generatedFiles.keySet().stream()
                .filter(k -> k.endsWith("/" + deviceClass + ".py"))
                .findFirst().orElse(null);
        assertNotNull(deviceFile, "Device model file not generated for " + deviceClass);

        String deviceContent = gen.generatedFiles.get(deviceFile);
        assertTrue(deviceContent.contains("DeviceControlled"),
                "Device class should extend DeviceControlled");
        assertTrue(deviceContent.contains("TYPE:"),
                "Device class should have TYPE annotation");
        assertTrue(deviceContent.contains("__init__(self, did: str)"),
                "Device constructor should accept did param");

        // Service files
        long serviceCount = gen.generatedFiles.keySet().stream()
                .filter(k -> k.endsWith(".py"))
                .filter(k -> !k.endsWith("/" + deviceClass + ".py"))
                .filter(k -> !k.contains("/properties/"))
                .filter(k -> !k.contains("/actions/"))
                .filter(k -> !k.contains("/events/"))
                .count();
        assertTrue(serviceCount >= 1, "Should generate service files, got " + serviceCount);

        gen.generatedFiles.forEach((path, content) -> {
            if (content.contains("ServiceControlled")) {
                assertTrue(content.contains("IID:"),
                        "Service should have IID:\n" + path);
                assertTrue(content.contains("__init__(self, did: str)"),
                        "Service constructor should accept did:\n" + path);
            }
        });

        // Property files
        gen.generatedFiles.forEach((path, content) -> {
            if (content.contains("PropertyControlled")) {
                assertTrue(content.contains("IID:"),
                        "Property should have IID constant");
                assertTrue(content.contains("Access("),
                        "Property should create Access");
            }
        });
    }
}
