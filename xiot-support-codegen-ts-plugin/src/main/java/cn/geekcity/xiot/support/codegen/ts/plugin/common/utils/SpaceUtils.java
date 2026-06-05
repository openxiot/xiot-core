package cn.geekcity.xiot.support.codegen.ts.plugin.common.utils;

public final class SpaceUtils {

    private SpaceUtils() {
    }

    public static String getSpaces(String key, int length) {
        int occupation = length - key.length();
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < occupation; ++i) {
            spaces.append(" ");
        }

        return spaces.toString();
    }
}
