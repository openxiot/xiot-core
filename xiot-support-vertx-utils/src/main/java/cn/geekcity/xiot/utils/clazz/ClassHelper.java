package cn.geekcity.xiot.utils.clazz;

import java.lang.reflect.Field;

public class ClassHelper {

    public static Object getFieldValue(Class<?> clazz, Object o, String fieldName, Object defaultValue) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(o);

        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return defaultValue;
        }
    }

    public static Object getFieldValue(ClassLoader loader, String className, String fieldName, Object defaultValue) {
        try {
            Class<?> clazz = loader.loadClass(className);
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(null);
        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return defaultValue;
        }
    }
}
