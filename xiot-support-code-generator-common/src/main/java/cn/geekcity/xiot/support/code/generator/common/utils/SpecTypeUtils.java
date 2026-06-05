package cn.geekcity.xiot.support.code.generator.common.utils;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;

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

    public static String getFileName(Urn type) {
        return getFileName(type.type(), type.model(), type.version());
    }

    public static String getFileName(UrnType type, String model, int version) {
        if (version == 1) {
            return getFileName(type, model);
        } else {
            return getFileName(type, model) + "_v" + version;
        }
    }

    private static String getFileName(UrnType type, String name) {
        name = type.toString() + "_" + name;
        name = name.replace("_", "-").replace(".", "-");
        String[] fragments = name.split("-");
        String result = String.join("_", fragments);

        if (Character.isDigit(result.charAt(0))) {
            return "x_" + result;
        }

        return result;
    }

    public static String getClassName(Urn type) {
        return getClassName(type.type(), type.model(), type.version());
    }

    public static String getClassName(UrnType type, String model, int version) {
        if (version == 1) {
            return getClassName(type, model);
        } else {
            return getClassName(type, model) + "V" + version;
        }
    }

    private static String getClassName(UrnType type, String name) {
        name = type.toString() + "_" + name;
        name = name.replace("_", "-").replace(".", "-");;
        String[] fragments = name.split("-");

        for (int i = 0; i < fragments.length; i++) {
            String str = fragments[i];
            fragments[i] = str.substring(0, 1).toUpperCase() + str.substring(1);
        }

        return String.join("", fragments);
    }

    public static String getInstanceName(UrnType type, String name) {
        name = type.toString() + "_" + name;

        name = name.replace("_", "-").replace(".", "-");;
        String[] fragments = name.split("-");
        String result =  String.join("_", fragments);

        if (Character.isDigit(result.charAt(0))) {
            return "x_" + result;
        }

        return result;
    }

    public static String getFolderName(Urn type) {
        return type.name()
                .replace(".", "_")
                .toLowerCase();
    }
}
