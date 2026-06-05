package cn.geekcity.xiot.support.codegen.vertx.plugin.greeting;

import org.gradle.api.DefaultTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.options.Option;

public class GreetingTask extends DefaultTask {

    private String instanceFolder = "default";

    public GreetingTask() {
        this.setGroup("codegen-vertx");
    }

    @Option(option = "folder", description = "Configures the Instance Folder.")
    public void setInstanceFolder(String folder) {
        this.instanceFolder = folder;
    }

    @Input
    public String getInstanceFolder() {
        return instanceFolder;
    }

    @TaskAction
    public void hello() {
        System.out.println("Hello from plugin 'cn.geekcity.xiot.support.codegen.vertx.plugin': " + instanceFolder);
    }
}
