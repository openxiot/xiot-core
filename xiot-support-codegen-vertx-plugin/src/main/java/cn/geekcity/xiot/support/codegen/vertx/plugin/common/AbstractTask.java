package cn.geekcity.xiot.support.codegen.vertx.plugin.common;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.support.code.generator.common.clazz.DeviceClazz;
import cn.geekcity.xiot.support.codegen.vertx.plugin.common.utils.FileUtils;
import io.vertx.core.json.JsonObject;
import org.gradle.api.DefaultTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.options.Option;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

public abstract class AbstractTask extends DefaultTask {
    protected String rootPath = getProject().getRootDir().getPath();
    protected String projectName = getProject().getName();
    protected String instanceFolder = "path/to/instances";
    protected String generatedFolder = "path/to/generated";
    protected String outputMappingFile = "path/to/mapping.json";
    protected File root;

    public AbstractTask() {
        this.setGroup("codegen-vertx");
        this.setDescription("generator device for controller code");
    }

    @Option(option = "instance", description = "Configures the Instance Folder.")
    public void setInstanceFolder(String folder) {
        System.out.println("setInstanceFolder: " + folder);
        this.instanceFolder = folder;
    }

    @Input
    public String getInstanceFolder() {
        return instanceFolder;
    }

    @Option(option = "generated", description = "Configures the generated Folder.")
    public void setGeneratedFolder(String folder) {
        System.out.println("setGeneratedFolder: " + folder);
        this.generatedFolder = folder;
    }

    @Input
    public String getGeneratedFolder() {
        return generatedFolder;
    }

    @Option(option = "output", description = "Configures the Output mapping file.")
    public void setOutputMappingFile(String path) {
        System.out.println("setOutputMappingFile: " + path);
        this.outputMappingFile = path;
    }

    @Input
    public String getOutputMappingFile() {
        return outputMappingFile;
    }

    @TaskAction
    public void generate() {
        System.out.println("root project: " + getProject().getRootProject());
        System.out.println("root dir: " + getProject().getRootDir());

        try {
            generateClasses();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected abstract void generateClasses() throws Exception;

    protected Map<String, String> generateClasses(String dest) throws Exception {
        FileUtils.remove(dest);
        FileUtils.mkdir(dest);

        root = FileUtils.getFolder(dest);
        List<File> files = FileUtils.getFiles(rootPath + "/" + projectName, instanceFolder);

        Map<String, String> classes = new HashMap<>();

        for (File file : files) {
            System.out.println("generate class for " + file.getPath());
            byte[] bytes = FileUtils.getBytes(file);
            JsonObject o = new JsonObject(new String(bytes, StandardCharsets.UTF_8));
            Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP, UrnType.SERVICE, UrnType.ACTION, UrnType.PROPERTY), o.getString(Spec.TYPE, ""));
            switch (type.type()) {
                case DEVICE:
                case GROUP: {
                    DeviceInstance instance = DeviceInstanceCodec.decode(o);
                    DeviceClazz clazz = generateClass(instance);
                    classes.put(instance.type().toString(), clazz.name());
                    break;
                }
            }
        }

        return classes;
    }

    protected abstract DeviceClazz generateClass(DeviceInstance instance) throws Exception;
}
