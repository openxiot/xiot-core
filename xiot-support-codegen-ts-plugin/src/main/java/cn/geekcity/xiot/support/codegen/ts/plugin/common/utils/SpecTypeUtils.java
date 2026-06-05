package cn.geekcity.xiot.support.codegen.ts.plugin.common.utils;

import cn.geekcity.xiot.spec.definition.urn.Urn;

public final class SpecTypeUtils {

    private SpecTypeUtils() {
    }

//    public static String getClassName(Urn type) {
//        String[] fragments = type.name().split("-");
//
//        for (int i = 0; i < fragments.length; i++) {
//            String str = fragments[i];
//            fragments[i] = str.substring(0, 1).toUpperCase() + str.substring(1);
//        }
//
//        return String.join("", fragments);
//    }

    public static String getClassName(Urn type) {
        return getClassName(type.model(), type.version());
    }

    public static String getClassName(String model, int version) {
        if (version == 1) {
            return getClassName(model);
        } else {
            return getClassName(model) + "V" + version;
        }
    }

    private static String getClassName(String name) {
        name = name.replaceAll("_", "-");
        String[] fragments = name.split("-");

        for (int i = 0; i < fragments.length; i++) {
            String str = fragments[i];
            fragments[i] = str.substring(0, 1).toUpperCase() + str.substring(1);
        }

        return String.join("", fragments);
    }

    public static String getInstanceName(String name) {
        name = name.replaceAll("_", "-");
        String[] fragments = name.split("-");

        for (int i = 1; i < fragments.length; i++) {
            String str = fragments[i];
            fragments[i] = str.substring(0, 1).toUpperCase() + str.substring(1);
        }

        return String.join("", fragments);
    }

    public static String getFolderName(Urn type) {
        return type.name()
                .replace(".", "_")
                .toLowerCase();
    }
}
