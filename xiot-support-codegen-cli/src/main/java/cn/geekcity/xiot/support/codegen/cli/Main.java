package cn.geekcity.xiot.support.codegen.cli;

import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.codegen.cli.generator.ControlledCToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControlledCppToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControlledJavaToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControlledPythonToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControlledTsToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControllerJavaToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControllerPythonToDirectory;
import cn.geekcity.xiot.support.codegen.cli.generator.ControllerTsToDirectory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

@Command(
        name = "xiot-codegen",
        mixinStandardHelpOptions = true,
        versionProvider = Main.VersionProvider.class,
        description = "根据产品功能描述文档，生成设备端/控制端代码。"
                + "%n输出目录结构：<out>/<role>/<lang>/<组织>/<类型>/<型号>/...")
public final class Main implements Callable<Integer> {

    @Option(names = "--spec", paramLabel = "<json|url|dir>", required = true,
            description = "产品功能描述文档：本地 JSON 文件路径、http(s) 链接，或本地目录（递归生成目录下所有设备）")
    String spec;

    @Option(names = "--lang", paramLabel = "<lang>", split = ",",
            description = "目标语言，可重复或用逗号分隔：java、python、ts、c、cpp（默认 java）")
    List<String> langs = new ArrayList<>();

    @Option(names = "--role", paramLabel = "<role>",
            description = "生成角色：device(设备端)、controller(控制端)、both(两者，默认)")
    String role = "both";

    @Option(names = "--out", paramLabel = "<dir>",
            description = "输出根目录（默认当前目录）")
    Path out = Paths.get(".");

    private static final Set<String> LANGS = new HashSet<>(Arrays.asList("java", "python", "ts", "c", "cpp"));

    public static void main(String[] args) {
        int code = new CommandLine(new Main()).execute(args);
        System.exit(code);
    }

    @Override
    public Integer call() throws Exception {
        List<String> langs = normalizeLangs();
        boolean wantDevice = isRole("device");
        boolean wantController = isRole("controller");

        List<DeviceInstance> instances = loadInstances(spec);
        Path base = Files.createDirectories(out).toAbsolutePath();

        int devices = 0;
        for (DeviceInstance instance : instances) {
            for (String lang : langs) {
                try {
                    if (wantDevice && supportsDevice(lang)) {
                        if (generateDevice(lang, base, instance) > 0) {
                            devices++;
                        }
                    } else if (wantDevice) {
                        System.err.println("[warn] 语言 " + lang + " 不支持设备端，跳过 device。");
                    }
                    if (wantController && supportsController(lang)) {
                        generateController(lang, base, instance);
                    } else if (wantController) {
                        System.err.println("[warn] 语言 " + lang + " 不支持控制端，跳过 controller。");
                    }
                } catch (Exception e) {
                    System.err.println("[skip] 生成失败 " + instance.type() + " (" + lang + ")：" + e);
                }
            }
        }

        System.out.println("完成：" + base);
        System.out.println("本次共生成 " + instances.size() + " 个设备实例（其中 " + devices + " 个成功生成设备端代码）。");
        return 0;
    }

    private List<DeviceInstance> loadInstances(String spec) throws IOException {
        List<DeviceInstance> instances = new ArrayList<>();
        Path specPath = Paths.get(spec);
        if (Files.isDirectory(specPath)) {
            try (Stream<Path> paths = Files.walk(specPath)) {
                paths.filter(p -> p.toString().endsWith(".json"))
                        .filter(p -> !p.getFileName().toString().startsWith("."))
                        .sorted()
                        .forEach(p -> {
                            try {
                                instances.add(SpecLoader.load(p.toString()));
                            } catch (Exception e) {
                                System.err.println("[skip] 无法解析 " + p + "：" + e.getMessage());
                            }
                        });
            }
        } else {
            instances.add(SpecLoader.load(spec));
        }
        return instances;
    }

    private int generateDevice(String lang, Path base, DeviceInstance instance) throws Exception {
        DirectoryIOSink sink = new DirectoryIOSink(base.resolve("device").resolve(lang));
        switch (lang) {
            case "java":
                return new ControlledJavaToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            case "python":
                return new ControlledPythonToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            case "ts":
                return new ControlledTsToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            case "c":
                return new ControlledCToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            case "cpp":
                return new ControlledCppToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            default:
                throw new IllegalStateException("不可到达: " + lang);
        }
    }

    private int generateController(String lang, Path base, DeviceInstance instance) throws Exception {
        DirectoryIOSink sink = new DirectoryIOSink(base.resolve("controller").resolve(lang));
        switch (lang) {
            case "java":
                return new ControllerJavaToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            case "python":
                return new ControllerPythonToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            case "ts":
                return new ControllerTsToDirectory(sink).createFiles(instance) != null ? 1 : 0;
            default:
                throw new IllegalStateException("不可到达: " + lang);
        }
    }

    private List<String> normalizeLangs() {
        List<String> result = new ArrayList<>();
        for (String raw : langs) {
            String lang = raw.trim().toLowerCase();
            if (!LANGS.contains(lang)) {
                System.err.println("[error] 不支持的语言: " + lang + "（可选 java/python/ts/c/cpp）");
                throw new IllegalArgumentException("不支持的 --lang: " + lang);
            }
            if (!result.contains(lang)) {
                result.add(lang);
            }
        }
        if (result.isEmpty()) {
            result.add("java");
        }
        return result;
    }

    private boolean isRole(String expected) {
        String r = role == null ? "both" : role.trim().toLowerCase();
        return "both".equals(r) || expected.equals(r);
    }

    private static boolean supportsDevice(String lang) {
        return "java".equals(lang) || "python".equals(lang) || "ts".equals(lang) || "c".equals(lang) || "cpp".equals(lang);
    }

    private static boolean supportsController(String lang) {
        return "java".equals(lang) || "python".equals(lang) || "ts".equals(lang);
    }

    /** 供 picocli --version 输出版本号。版本号来自构建时注入的资源文件，避免与 build.gradle 里的 project.version 脱节。 */
    public static final class VersionProvider implements CommandLine.IVersionProvider {
        @Override
        public String[] getVersion() {
            return new String[]{"xiot-codegen " + loadVersion()};
        }
    }

    private static String loadVersion() {
        try (InputStream in = Main.class.getResourceAsStream("/codegen-version.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String version = props.getProperty("version");
                if (version != null && !version.trim().isEmpty()) {
                    return version.trim();
                }
            }
        } catch (IOException ignored) {
            // 资源缺失或解析失败时退回 "dev"
        }
        return "dev";
    }
}