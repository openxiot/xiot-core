package cn.geekcity.xiot.support.vertx.database.proxy;

public class Store {

    public static final class Device {

        public static final String TABLE = "device";

        /**
         * The DeviceID of the Summary
         * <P>Type: TEXT</P>
         */
        public static final String DID = "_DID";

        /**
         * The Type of the Summary
         * <P>Type: TEXT</P>
         */
        public static final String TYPE = "_TYPE";

        /**
         * The status of the Summary
         * <P>Type: INTEGER</P>
         */
        public static final String ONLINE = "_ONLINE";

        /**
         * The parentId of the Summary
         * <P>Type: TEXT</P>
         */
        public static final String PARENT_ID = "_PARENT_ID";

        /**
         * The rootId of the Summary
         * <P>Type: TEXT</P>
         */
        public static final String ROOT_ID = "_ROOT_ID";

        /**
         * The Members of the Summary
         * <P>Type: TEXT</P>
         */
        public static final String MEMBERS = "_MEMBERS";

        /**
         * The protocol of the Summary (zigbee/btmesh)
         * <P>Type: TEXT</P>
         */
        public static final String PROTOCOL = "_PROTOCOL";

        public static final String[] FIELDS = new String[] {
                DID,
                TYPE,
                ONLINE,
                PROTOCOL,
                PARENT_ID,
                ROOT_ID,
                MEMBERS,
        };
    }

    public static class Shadow {
        public static final String TABLE = "device_shadow";
        public static final String DID = "did";
        public static final String SHADOWS = "shadows";
        public static final String TIMESTAMP = "timestamp";
        public static final String[] FIELDS = new String[] {
                DID,
                SHADOWS,
                TIMESTAMP
        };
    }
}
