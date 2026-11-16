package cn.geekcity.xiot.support.codegen.cli;

import cn.geekcity.xiot.support.code.generator.common.handler.FileHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 把生成器的 FileHandler 写到真实的本地目录。
 */
public final class DirectoryIOSink implements FileHandler {

    private final Path base;

    public DirectoryIOSink(Path base) {
        this.base = base;
    }

    @Override
    public String parentDir() {
        return "";
    }

    @Override
    public String mkdir(String log, String... folders) {
        String path = String.join("/", folders);
        try {
            Files.createDirectories(base.resolve(path));
        } catch (IOException e) {
            throw new RuntimeException("mkdir failed: " + path, e);
        }
        return path;
    }

    @Override
    public boolean mkdirIfNecessary(String folder) {
        try {
            Files.createDirectories(base.resolve(folder));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public void write(String folder, String name, String ext, String content) {
        try {
            Path target = base.resolve(folder).resolve(name + ext);
            Files.createDirectories(target.getParent());
            Files.write(target, content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("write failed: " + folder + "/" + name + ext, e);
        }
    }
}