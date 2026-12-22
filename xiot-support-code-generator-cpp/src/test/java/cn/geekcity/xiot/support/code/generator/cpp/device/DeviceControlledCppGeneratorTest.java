package cn.geekcity.xiot.support.code.generator.cpp.device;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.code.generator.cpp.device.controlled.CppSupportHeader;
import cn.geekcity.xiot.support.code.generator.cpp.device.controlled.DeviceControlledCppGenerator;
import io.vertx.core.json.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DeviceControlledCppGeneratorTest {

    static DeviceInstance decode(Path f) {
        return DeviceInstanceCodec.decode(new JsonObject(readAll(f)));
    }

    static String readAll(Path f) {
        try {
            return new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static class TestCppGenerator extends DeviceControlledCppGenerator {
        final Map<String, String> generatedFiles = new LinkedHashMap<>();
        final Path baseOutput = Paths.get("build", "generated-test", "cpp", "controlled").toAbsolutePath();

        @Override
        public String parentDir() {
            return "";
        }

        @Override
        public String mkdir(String log, String... folders) {
            String path = String.join("/", folders);
            try {
                Files.createDirectories(baseOutput.resolve(path));
            } catch (IOException ignored) {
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
            String key = (folder.isEmpty() ? "" : folder + "/") + name + ext;
            generatedFiles.put(key, content);
            try {
                Path output = baseOutput.resolve(folder).resolve(name + ext);
                Files.createDirectories(output.getParent());
                Files.write(output, content.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    void testDeviceHeaderAndCppGenerated() throws Exception {
        Path spec = Paths.get("src", "test", "resources", "loach_b4.json").toAbsolutePath().normalize();
        DeviceInstance instance = decode(spec);
        TestCppGenerator gen = new TestCppGenerator();
        DeviceClazz clazz = gen.createFiles(instance);

        assertNotNull(clazz);
        String folder = clazz.folder();
        assertTrue(gen.generatedFiles.containsKey(folder + "/CppSupport.h"), "CppSupport.h missing");
        assertEquals(CppSupportHeader.CONTENT, gen.generatedFiles.get(folder + "/CppSupport.h"));
        String deviceHeader = gen.generatedFiles.get(folder + "/" + clazz.name() + ".h");
        String deviceCpp = gen.generatedFiles.get(folder + "/" + clazz.name() + ".cpp");
        assertNotNull(deviceHeader, "device header missing: " + gen.generatedFiles.keySet());
        assertNotNull(deviceCpp, "device cpp missing");
        assertTrue(deviceHeader.contains("class " + clazz.name() + " : public ::xiot::support::DeviceControlled"));
        assertTrue(deviceHeader.contains("static constexpr const char* TYPE ="));
        assertTrue(deviceHeader.contains(instance.type().toString()));
        assertTrue(deviceCpp.contains("addService(std::make_shared<"));
        assertTrue(gen.generatedFiles.keySet().stream().anyMatch(k -> k.contains("/properties/") && k.endsWith(".h")));
        assertTrue(gen.generatedFiles.keySet().stream().anyMatch(k -> k.contains("/properties/PropertyOn.h")));
    }

    @Test
    void testEventArgumentsGenerated() throws Exception {
        Path spec = Paths.get("src", "test", "resources", "event_notify.json").toAbsolutePath().normalize();
        DeviceInstance instance = decode(spec);
        TestCppGenerator gen = new TestCppGenerator();
        gen.createFiles(instance);

        String eventHeaderKey = gen.generatedFiles.keySet().stream()
                .filter(k -> k.contains("/events/") && k.endsWith("EventUpgradeProgressChanged.h"))
                .findFirst().orElse(null);
        assertNotNull(eventHeaderKey, "event header not generated: " + gen.generatedFiles.keySet());
        String eventHeader = gen.generatedFiles.get(eventHeaderKey);
        String eventCpp = gen.generatedFiles.get(eventHeaderKey.replace(".h", ".cpp"));
        assertTrue(eventHeader.contains("class EventUpgradeProgressChanged : public ::xiot::support::EventControlled"));
        assertTrue(eventHeader.contains("void trigger(const std::string& _deviceId"));
        assertTrue(eventHeader.contains("firmware_md5"));
        assertTrue(eventCpp.contains("observers"));
        assertTrue(eventCpp.contains("toArguments("));
        assertTrue(eventCpp.contains("firmware_size"));
        assertTrue(gen.generatedFiles.keySet().stream().anyMatch(k -> k.endsWith("/properties/PropertyFirmwareSize.h")));
    }

    @Test
    void testCombinationGenerated() throws Exception {
        Path spec = Paths.get("src", "test", "resources", "loach_combination.json").toAbsolutePath().normalize();
        DeviceInstance instance = decode(spec);
        TestCppGenerator gen = new TestCppGenerator();
        gen.createFiles(instance);

        String comb = gen.generatedFiles.entrySet().stream()
                .filter(e -> e.getKey().contains("/properties/") && e.getValue().contains("class Value"))
                .map(Map.Entry::getValue).findFirst().orElse(null);
        assertNotNull(comb, "combination property class missing:\n" + gen.generatedFiles.keySet());
        assertTrue(comb.contains("class Value"));
        assertTrue(comb.contains("xiot::json::JsonValue toMap() const"));
        String combCpp = gen.generatedFiles.entrySet().stream()
                .filter(e -> e.getKey().endsWith(".cpp") && e.getValue().contains("::Value::Value("))
                .map(Map.Entry::getValue).findFirst().orElse(null);
        assertNotNull(combCpp, "combination cpp missing");
        assertTrue(combCpp.contains("namespace xiot::generated"));

        String actionHeader = gen.generatedFiles.entrySet().stream()
                .filter(e -> e.getKey().contains("/actions/") && e.getKey().endsWith("ActionAddPollingTask.h"))
                .map(Map.Entry::getValue).findFirst().orElse(null);
        assertNotNull(actionHeader, "action header missing");
        assertTrue(actionHeader.contains("class Result"));
        assertTrue(actionHeader.contains("class Invocation"));
        assertTrue(actionHeader.contains("std::vector<"));
        String actionCpp = gen.generatedFiles.entrySet().stream()
                .filter(e -> e.getKey().contains("/actions/") && e.getKey().endsWith("ActionAddPollingTask.cpp"))
                .map(Map.Entry::getValue).findFirst().orElse(null);
        assertNotNull(actionCpp, "action cpp missing");
        assertTrue(actionCpp.contains("参数值太少了"));
        assertTrue(actionCpp.contains("参数没有找到"));
    }

    static Stream<Arguments> validSpecInstances() throws IOException {
        List<Arguments> args = new ArrayList<>();
        Path specDir = Paths.get("..", "resources", "spec", "instance", "device").normalize();
        if (Files.isDirectory(specDir)) {
            try (Stream<Path> files = Files.walk(specDir)) {
                files.filter(f -> f.toString().endsWith(".json")).forEach(f -> {
                    try {
                        DeviceInstance instance = decode(f);
                        if (instance.type().organization() != null && instance.type().model() != null) {
                            args.add(Arguments.of(f.getFileName().toString(), instance));
                        }
                    } catch (Exception ignored) {
                    }
                });
            }
        }
        return args.stream();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validSpecInstances")
    void testGenerateAll(String urn, DeviceInstance instance) throws Exception {
        TestCppGenerator gen = new TestCppGenerator();
        DeviceClazz clazz = gen.createFiles(instance);
        assertNotNull(clazz, "should return DeviceClazz for " + instance.type());
        assertFalse(gen.generatedFiles.isEmpty(), "Should generate at least one file for " + instance.type());
    }

    @Test
    void testRobustnessSamples() throws Exception {
        String[] samples = {
            "xiot/urn_xiot-spec_device_lightbulb_00000001_ouyang_demo_2.json",
            "xiot/urn_xiot-spec_device_air-conditioner_0000A004_aden_a1_1.json",
            "xiot/urn_xiot-spec_device_washer_0000A01F_whp_wgf80870bi_1.json",
            "xiot/urn_xiot-spec_device_light_0000A001_boer_light1_1.json"
        };
        Path base = Paths.get("build", "robustness", "cpp").toAbsolutePath().normalize();
        Files.createDirectories(base);
        for (String s : samples) {
            Path spec = Paths.get("..", "resources", "spec", "instance", "device", s).normalize();
            DeviceInstance instance = decode(spec);
            TestCppGenerator gen = new TestCppGenerator();
            DeviceClazz clazz = gen.createFiles(instance);
            assertNotNull(clazz);
            assertFalse(gen.generatedFiles.isEmpty(), "no files for " + s);
            Path out = base.resolve(s.substring(s.lastIndexOf('/') + 1).replace(".json", ""));
            Files.createDirectories(out);
            for (Map.Entry<String, String> e : gen.generatedFiles.entrySet()) {
                Path f = out.resolve(e.getKey());
                Files.createDirectories(f.getParent());
                Files.write(f, e.getValue().getBytes(StandardCharsets.UTF_8));
            }
        }
    }
}
