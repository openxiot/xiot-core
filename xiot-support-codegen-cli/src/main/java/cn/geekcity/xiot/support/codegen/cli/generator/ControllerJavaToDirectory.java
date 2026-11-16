package cn.geekcity.xiot.support.codegen.cli.generator;

import cn.geekcity.xiot.support.code.generator.java.device.controller.DeviceControllerJavaGenerator;
import cn.geekcity.xiot.support.codegen.cli.DirectoryIOSink;

/**
 * 生成 Java 控制端代码到本地目录。
 */
public final class ControllerJavaToDirectory extends DeviceControllerJavaGenerator {

    private final DirectoryIOSink sink;

    public ControllerJavaToDirectory(DirectoryIOSink sink) {
        this.sink = sink;
    }

    @Override
    public String parentDir() {
        return sink.parentDir();
    }

    @Override
    public String mkdir(String log, String... folders) {
        return sink.mkdir(log, folders);
    }

    @Override
    public boolean mkdirIfNecessary(String folder) {
        return sink.mkdirIfNecessary(folder);
    }

    @Override
    public void write(String folder, String name, String ext, String content) {
        sink.write(folder, name, ext, content);
    }
}