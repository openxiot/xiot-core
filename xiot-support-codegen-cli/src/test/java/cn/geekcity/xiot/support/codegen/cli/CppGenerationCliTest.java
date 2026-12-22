package cn.geekcity.xiot.support.codegen.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class CppGenerationCliTest {

    @Test
    void generatesCppDeviceCode(@TempDir Path out) {
        Path spec = Paths.get("..", "xiot-support-code-generator-cpp", "src", "test", "resources", "loach_b4.json")
                .toAbsolutePath().normalize();
        assertTrue(Files.isRegularFile(spec), "spec not found: " + spec);

        int code = new CommandLine(new Main()).execute(
                "--spec", spec.toString(),
                "--lang", "cpp",
                "--role", "device",
                "--out", out.toString());
        assertEquals(0, code);

        Path generated = out.resolve("device").resolve("cpp")
                .resolve("loach").resolve("_switch").resolve("_b4");
        assertTrue(Files.isDirectory(generated), "generated device dir missing: " + generated);
        assertTrue(Files.isRegularFile(generated.resolve("CppSupport.h")), "CppSupport.h missing");
        assertTrue(Files.isRegularFile(generated.resolve("DeviceB4.h")), "DeviceB4.h missing");
        assertTrue(Files.isRegularFile(generated.resolve("DeviceB4.cpp")), "DeviceB4.cpp missing");
        assertTrue(Files.isDirectory(generated.resolve("_switch2").resolve("properties")),
                "service/property folders missing");
        assertFalse(Files.exists(out.resolve("controller").resolve("cpp")),
                "cpp controller code should not be generated");
    }
}
