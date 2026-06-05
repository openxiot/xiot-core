package cn.geekcity.xiot.support.code.generator.common.handler;

public interface FileHandler {

    // 源文件所在的父目录
    String parentDir();

    // 返回创建的目录
    String mkdir(String log, String... folders);

    // 如果有必要，则创建目录，创建完成，返回true，失败或者没有创建，返回false;
    boolean mkdirIfNecessary(String folder);

    // 写文件
    void write(String folder, String name, String ext, String content);
}
