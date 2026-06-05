package cn.geekcity.xiot.spec.where;

public enum Where {
    LOCAL("local"),
    CLUSTER("cluster"),
    CLOUD("cloud"),
    LOCAL_AND_CLOUD("local-and-cloud");

    final String value;

    Where(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }

    public static Where of(String value) {
        for (Where where : Where.values()) {
            if (where.value.equals(value)) {
                return where;
            }
        }
        return null;
    }
}