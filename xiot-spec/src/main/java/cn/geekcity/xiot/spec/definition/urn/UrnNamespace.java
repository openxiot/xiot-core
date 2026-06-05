package cn.geekcity.xiot.spec.definition.urn;

import java.util.HashMap;
import java.util.Map;

public class UrnNamespace {

    private static final Object classLock = "UrnNamespace";
    private static UrnNamespace instance = null;
    private final Map<String, String> namespaces = new HashMap<>();

    public static UrnNamespace getInstance() {
        synchronized (classLock) {
            if (instance == null) {
                instance = new UrnNamespace();
            }

            return instance;
        }
    }

    private UrnNamespace() {
        namespaces.put("homekit-spec", "-0000-1000-8000-0026BB765291");
    }

    public String getSuffixUUID(String namespace) {
        return namespaces.get(namespace);
    }
}