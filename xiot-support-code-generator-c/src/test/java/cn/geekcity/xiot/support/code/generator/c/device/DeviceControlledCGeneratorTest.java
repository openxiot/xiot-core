package cn.geekcity.xiot.support.code.generator.c.device;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.c.device.controlled.DeviceControlledCGenerator;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import io.vertx.core.json.JsonObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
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

/**
 * C 受控端生成器测试：生成后做结构断言（IID.h / Product / Service / Property / ProductCreate / handler）。
 */
class DeviceControlledCGeneratorTest {

    static Path b4Spec;

    @BeforeAll
    static void setup() throws IOException {
        b4Spec = Paths.get("src", "test", "resources", "loach_b4.json").toAbsolutePath().normalize();
        assertTrue(Files.isRegularFile(b4Spec), "loach_b4.json not found: " + b4Spec);
    }

    static DeviceInstance decode(Path f) {
        return DeviceInstanceCodec.decode(new JsonObject(readAll(f)));
    }

    static String readAll(Path f) {
        try {
            return new String(Files.readAllBytes(f));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static class TestCGenerator extends DeviceControlledCGenerator {
        final Map<String, String> generatedFiles = new LinkedHashMap<>();
        final Path baseOutput = Paths.get("build", "generated-test", "c", "controlled");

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
            generatedFiles.put((folder.isEmpty() ? "" : folder + "/") + name + ext, content);
            try {
                Path output = baseOutput.resolve(folder).resolve(name + ext);
                Files.createDirectories(output.getParent());
                Files.write(output, content.getBytes());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    void testB4GeneratesExpectedArtifacts() throws Exception {
        DeviceInstance instance = decode(b4Spec);
        TestCGenerator gen = new TestCGenerator();
        gen.createFiles(instance);

        assertTrue(gen.generatedFiles.containsKey("product/iid/IID.h"), "IID.h missing");
        assertTrue(gen.generatedFiles.containsKey("product/ProductCreate.h"), "ProductCreate.h missing");
        assertTrue(gen.generatedFiles.containsKey("product/ProductCreate.c"), "ProductCreate.c missing");
        // 注意：impl/product_impl.c 不再由生成器生成（由工程师在工程内自行实现，见 fcb8d5a）
        assertTrue(gen.generatedFiles.containsKey("impl/product_impl.h"), "product_impl.h missing");
        assertTrue(gen.generatedFiles.containsKey("product/handler/OnPropertyGet.c"), "OnPropertyGet.c missing");
        assertTrue(gen.generatedFiles.containsKey("product/handler/OnPropertySet.c"), "OnPropertySet.c missing");
        assertTrue(gen.generatedFiles.containsKey("product/handler/OnActionInvoke.c"), "OnActionInvoke.c missing");
        // b4 不含事件 → 不应生成事件通知封装
        assertFalse(gen.generatedFiles.containsKey("impl/event_occurred.h"), "b4 has no events, event_occurred.h should not be generated");
        assertFalse(gen.generatedFiles.containsKey("impl/event_occurred.c"), "b4 has no events, event_occurred.c should not be generated");

        // 至少一个 service 的 definition 与 handler
        boolean hasServiceDef = gen.generatedFiles.keySet().stream()
                .anyMatch(k -> k.matches("product/definition/S_\\d+_.*/S_\\d+_.*\\.c"));
        assertTrue(hasServiceDef, "no service definition generated:\n" + gen.generatedFiles.keySet());
        assertTrue(gen.generatedFiles.keySet().stream().anyMatch(k -> k.endsWith("_doGet.c")), "doGet missing");
        assertTrue(gen.generatedFiles.keySet().stream().anyMatch(k -> k.endsWith("_doSet.c")), "doSet missing");

        // Property 工厂要有 Property_NewInstance；IID.h 要有 IID_ 宏；impl 有 getter
        String someProperty = gen.generatedFiles.entrySet().stream()
                .filter(e -> e.getKey().contains("/properties/") && e.getKey().endsWith(".c"))
                .map(Map.Entry::getValue).findFirst().orElse(null);
        assertNotNull(someProperty, "no property .c generated");
        assertTrue(someProperty.contains("Property_NewInstance"), "property factory should call Property_NewInstance");
        assertTrue(gen.generatedFiles.get("product/iid/IID.h").contains("#define IID_"), "IID.h should define IID macros");
        assertTrue(gen.generatedFiles.get("impl/product_impl.h").contains("get_"),
                "product_impl.h should declare getters");
    }

    /**
     * 事件通知封装：含事件（含参数）的产品应生成 impl/event_occurred.{h,c}，
     * 声明/实现/通知调用/wire 组装与手写样例 doc/c/loach_yt4g01_1 一致。
     */
    @Test
    void testEventOccurredGenerated() throws Exception {
        Path spec = Paths.get("src", "test", "resources", "event_notify.json").toAbsolutePath().normalize();
        DeviceInstance instance = decode(spec);
        TestCGenerator gen = new TestCGenerator();
        gen.createFiles(instance);

        assertTrue(gen.generatedFiles.containsKey("impl/event_occurred.h"), "event_occurred.h missing");
        assertTrue(gen.generatedFiles.containsKey("impl/event_occurred.c"), "event_occurred.c missing");
        String h = gen.generatedFiles.get("impl/event_occurred.h");
        String c = gen.generatedFiles.get("impl/event_occurred.c");

        // 函数声明（.h）与定义（.c）都存在，参数按 piid 升序
        assertTrue(h.contains("#ifndef __EVENT_OCCURRED_H__"), "event_occurred.h guard missing");
        assertTrue(h.contains("void event_5_2_upgrade_progress_changed("), "notify decl missing in .h");
        assertTrue(c.contains("void event_5_2_upgrade_progress_changed("), "notify impl missing in .c");

        for (String argSig : new String[]{
                "uint32_t firmware_size",
                "const char * firmware_md5",
                "const char * firmware_revision",
                "const char * firmware_url",
                "uint8_t progress",
                "bool verify",
                "float factor"}) {
            assertTrue(h.contains(argSig), ".h missing arg: " + argSig);
            assertTrue(c.contains(argSig), ".c missing arg: " + argSig);
        }

        // wire 组装：piid 用 IID 宏、值按 format 落 Add*（加进 values 数组，不传给 arg 对象）
        assertTrue(c.contains("JsonObject_PutInteger(arg, \"piid\", IID_5_2_FirmwareSize)"), "piid macro missing");
        assertTrue(c.contains("JsonArray_AddInteger(values, (int32_t)firmware_size)"), "uint32 add missing");
        assertTrue(c.contains("JsonArray_AddString(values, firmware_md5)"), "string add missing");
        assertTrue(c.contains("JsonArray_AddInteger(values, (int32_t)progress)"), "uint8 add missing");
        assertTrue(c.contains("JsonArray_AddBoolean(values, verify)"), "bool add missing");
        assertTrue(c.contains("JsonArray_AddFloat(values, factor)"), "float add missing");

        // 通知调用：service iid 宏 + 事件 iid 宏
        assertTrue(c.contains("Product_NotifyEventOccurred(product, IID_5_UpgradeService, IID_5_2_UpgradeProgressChanged, args)"),
                "notify call missing or iid macros wrong");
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
        TestCGenerator gen = new TestCGenerator();
        DeviceClazz clazz = gen.createFiles(instance);

        assertNotNull(clazz, "should return DeviceClazz for " + instance.type());
        assertFalse(gen.generatedFiles.isEmpty(), "Should generate at least one file for " + instance.type());
    }

    /**
     * 健壮性：挑选含 combination / 动作 / 事件 / 约束 的代表样例，各生成到独立目录
     * （build/robustness/c/<name>/），供外部对产物做真实编译。
     */
    @Test
    void testRobustnessSamples() throws Exception {
        String[] samples = {
            "xiot/urn_xiot-spec_device_lightbulb_00000001_ouyang_demo_2.json", // combination
            "xiot/urn_xiot-spec_device_air-conditioner_0000A004_aden_a1_1.json", // actions
            "xiot/urn_xiot-spec_device_washer_0000A01F_whp_wgf80870bi_1.json", // actions/events
            "xiot/urn_xiot-spec_device_light_0000A001_boer_light1_1.json"      // events + range/unit
        };
        Path base = Paths.get("build", "robustness", "c").toAbsolutePath().normalize();
        Files.createDirectories(base);
        for (String s : samples) {
            Path spec = Paths.get("..", "resources", "spec", "instance", "device", s).normalize();
            DeviceInstance instance = decode(spec);
            TestCGenerator gen = new TestCGenerator();
            DeviceClazz clazz = gen.createFiles(instance);
            assertNotNull(clazz);
            assertFalse(gen.generatedFiles.isEmpty(), "no files for " + s);
            // 复制到独立目录 build/robustness/c/<name>/
            Path out = base.resolve(s.substring(s.lastIndexOf('/') + 1).replace(".json", ""));
            Files.createDirectories(out);
            for (Map.Entry<String, String> e : gen.generatedFiles.entrySet()) {
                Path f = out.resolve(e.getKey());
                Files.createDirectories(f.getParent());
                Files.write(f, e.getValue().getBytes());
            }
        }
    }
}