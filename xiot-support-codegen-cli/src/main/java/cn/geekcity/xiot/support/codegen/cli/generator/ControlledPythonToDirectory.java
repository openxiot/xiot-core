package cn.geekcity.xiot.support.codegen.cli.generator;

import cn.geekcity.xiot.support.code.generator.python.device.controlled.DeviceControlledPythonGenerator;
import cn.geekcity.xiot.support.codegen.cli.DirectoryIOSink;

/**
 * 生成 Python 设备端（受控端）代码到本地目录。
 */
public final class ControlledPythonToDirectory extends DeviceControlledPythonGenerator {

    private final DirectoryIOSink sink;

    public ControlledPythonToDirectory(DirectoryIOSink sink) {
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