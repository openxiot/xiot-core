package cn.geekcity.zcl.spec.definition.type;

public class ClusterType extends Urn {

    public ClusterType(String string) {
        super(UrnType.CLUSTER, string, false);
    }

    public ClusterType(String string, boolean exception) {
        super(UrnType.CLUSTER, string, exception);
    }

    public static ClusterType parse(String string) {
        return new ClusterType(string, true);
    }
}