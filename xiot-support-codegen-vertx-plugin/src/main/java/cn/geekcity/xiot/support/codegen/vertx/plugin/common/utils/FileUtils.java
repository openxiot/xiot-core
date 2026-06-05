package cn.geekcity.xiot.support.codegen.vertx.plugin.common.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FileUtils {

    public static String resolvePath(String path) {
        return path.replaceAll("/", "\\" + File.separator);
    }

    public static Writer writer(String folder, String path) throws IOException {
        String[] names = path.split("/");
        for (int i = 0; i < names.length; i++) {
            if (i < names.length - 1) {
                String name = String.join(File.separator, Arrays.copyOfRange(names, 0, i + 1));
                String p = folder + "/" + name;
                mkdirIfNecessary(p);
            }
        }

        return new OutputStreamWriter(Files.newOutputStream(Paths.get(folder + "/" + path)), StandardCharsets.UTF_8) {
            @Override
            public void close() throws IOException {
                super.close();
            }
        };
    }

    public static Writer writer(String folder, String name, String ext) throws IOException {
        folder = resolvePath(folder);
        if (FileUtils.mkdirIfNecessary(folder)) {
            System.out.println("mkdir: " + folder);
        }

        String fileName = folder + File.separator + name + ext;
        System.out.println("writer: " + fileName);

        return new OutputStreamWriter(Files.newOutputStream(Paths.get(fileName)), StandardCharsets.UTF_8) {
            @Override
            public void close() throws IOException {
                super.close();
            }
        };
    }

    public static void remove(String dir) throws IOException {
        dir = resolvePath(dir);
        Path sourceLocation = Paths.get(dir);
        if (!Files.exists(sourceLocation)) {
            return;
        }
        Files.walk(sourceLocation)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
    }

    public static boolean mkdirIfNecessary(String folder) {
        folder = resolvePath(folder);
        File f = new File(folder);
        if (f.exists()) {
            return false;
        }

        if (!f.mkdirs()) {
            throw new IllegalArgumentException("mkdir failed: " + folder);
        }

        return true;
    }

    public static File mkdir(String... arguments) throws IOException {
        return mkdir(Arrays.stream(arguments).collect(Collectors.toList()));
    }

    public static File mkdir(List<String> arguments) throws IOException {
        String dir = String.join(File.separator, arguments);
        dir = resolvePath(dir);

        File f = new File(dir);

        if (f.exists()) {
            return f;
        }

        System.out.println("mkdir: " + dir);

        if (!f.mkdirs()) {
            throw new IllegalArgumentException("mkdir failed: " + dir);
        }

        return f;
    }

    public static File getFolder(String... arguments) throws FileNotFoundException {
        List<String> names = Arrays.stream(arguments).collect(Collectors.toList());
        String dir = String.join(File.separator, names);
        dir = resolvePath(dir);

        File f = new File(dir);
        if (!f.exists()) {
            throw new FileNotFoundException(dir);
        }

        if (f.isFile()) {
            throw new FileNotFoundException("not folder: " + dir);
        }

        return f;
    }

    public static List<File> getFiles(String... arguments) throws FileNotFoundException {
        File[] list = getFolder(arguments).listFiles();
        if (list == null) {
            return new ArrayList<>();
        }

        return Arrays.stream(list).filter(File::isFile).collect(Collectors.toList());
    }

    public static byte[] getBytes(File file) throws IOException {
        try (FileInputStream is = new FileInputStream(file)) {
            byte[] bytes = new byte[is.available()];
            int size = is.read(bytes);
            return bytes;
        }
    }
}
