package cn.geekcity.xiot.support.code.generator.python.device.common.ftl.device;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class SourceFtl {

    protected Supplier<String> parentPath;

    // 以当前目录为准：子文件夹路径
    protected List<String> relativeFolders;

    // 以当前目录为准：父目录路径
    protected List<String> parentFolders;

    public SourceFtl(Supplier<String> parentPath) {
        this.parentPath = parentPath;
        this.parentFolders = getFolders(parentPath.get());
    }

    protected Supplier<String> getParentPath() {
        return parentPath;
    }

    protected List<String> getFolders(String path) {
        return Arrays.stream(path.replace("-", "").split("/")).collect(Collectors.toList());

////        String[] list = path.split("/java/");
//        String[] list = path.split("/");
//        if (list.length > 1) {
//            String str = list[list.length - 1].replace("-", "");
//            return Arrays.stream(str.split("/")).collect(Collectors.toList());
//        } else {
//            for (int i = 0; i < list.length; i++) {
//                System.out.format("path[%d]: %s\n", i, list[i]);
//            }
//
//            return new ArrayList<>();
//        }
    }
}
