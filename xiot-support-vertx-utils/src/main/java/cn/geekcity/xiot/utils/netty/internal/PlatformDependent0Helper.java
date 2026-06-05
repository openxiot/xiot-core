package cn.geekcity.xiot.utils.netty.internal;

import java.lang.reflect.Field;

public class PlatformDependent0Helper {

    public static void setJavaVersion(int version) {
        try {
            Class<?> clazz = Class.forName("io.netty.util.internal.PlatformDependent0");
            Field field = clazz.getDeclaredField("JAVA_VERSION");
            field.setAccessible(true);
            field.set(null, version);
        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }
}
