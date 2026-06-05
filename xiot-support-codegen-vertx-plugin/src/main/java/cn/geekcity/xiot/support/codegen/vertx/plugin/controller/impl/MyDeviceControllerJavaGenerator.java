package cn.geekcity.xiot.support.codegen.vertx.plugin.controller.impl;

import cn.geekcity.xiot.support.code.generator.java.device.controller.DeviceControllerJavaGenerator;
import cn.geekcity.xiot.support.codegen.vertx.plugin.common.utils.FileUtils;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MyDeviceControllerJavaGenerator extends DeviceControllerJavaGenerator {

    private final File root;
    private final String rootPath;
    private final String projectName;
    private final String outputMappingFile;

    public MyDeviceControllerJavaGenerator(
            File root,
            String rootPath,
            String projectName,
            String outputMappingFile
    ) {
        this.root = root;
        this.rootPath = rootPath;
        this.projectName = projectName;
        this.outputMappingFile = outputMappingFile;
    }

    @Override
    public String parentDir() {
        return "";
    }

    @Override
    public String mkdir(String log, String... arguments) {
        try {
            List<String> names = new ArrayList<>();
            names.add(root.getPath());
            names.addAll(Arrays.stream(arguments).collect(Collectors.toList()));

            File folder = FileUtils.mkdir(names);
            return folder.getPath().replaceAll("\\\\", "/");
        } catch (IOException e) {
            return "";
        }
    }

    @Override
    public boolean mkdirIfNecessary(String folder) {
        return FileUtils.mkdirIfNecessary(folder);
    }

    @Override
    public void write(String folder, String name, String ext, String content) {
        try {
            Writer writer = FileUtils.writer(rootPath + "/" + projectName, outputMappingFile);
            writer.write(content);
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
