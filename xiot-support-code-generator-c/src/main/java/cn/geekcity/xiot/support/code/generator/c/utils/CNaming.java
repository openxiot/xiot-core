package cn.geekcity.xiot.support.code.generator.c.utils;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;

/**
 * C 被控端代码的命名与映射工具。
 *
 * 命名约定（对齐 doc/c 参考样例）：
 *  - Service :  S_&lt;siid&gt;_&lt;PascalName&gt; ，如 S_2_Switch
 *  - Property:  P_&lt;siid&gt;_&lt;piid&gt;_&lt;PascalName&gt; ，如 P_2_1_On
 *  - Action  :  A_&lt;siid&gt;_&lt;aid&gt;_&lt;PascalName&gt;
 *  - Event   :  E_&lt;siid&gt;_&lt;eid&gt;_&lt;PascalName&gt;
 *  - Product :  Product_&lt;PascalOrg&gt;_&lt;model&gt; ，如 Product_Loach_b4
 *  - IID 宏  :  IID_&lt;siid&gt;_&lt;PascalName&gt; / IID_&lt;siid&gt;_&lt;iid&gt;_&lt;PascalName&gt;
 */
public final class CNaming {

    private CNaming() {
    }

    /**
     * "device-information" -&gt; "DeviceInformation"
     *
     * @param name URN 名称，段之间以 '-'（或 '.'）分隔
     * @return 每段首字母大写的拼接结果
     */
    public static String pascal(String name) {
        String[] parts = name.replace(".", "-").split("-");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) {
                continue;
            }
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }

    /**
     * "upgrade-progress-changed" -&gt; "upgrade_progress_changed"
     *
     * @param name URN 名称，段之间以 '-'（或'.'）分隔
     * @return 全小写、以 '_' 连接的 snake_case
     */
    public static String snake(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        return name.replace("-", "_").replace(".", "_").toLowerCase();
    }

    public static String serviceId(int siid, String urnName) {
        return "S_" + siid + "_" + pascal(urnName);
    }

    public static String propertyId(int siid, int piid, String urnName) {
        return "P_" + siid + "_" + piid + "_" + pascal(urnName);
    }

    public static String actionId(int siid, int aiid, String urnName) {
        return "A_" + siid + "_" + aiid + "_" + pascal(urnName);
    }

    public static String eventId(int siid, int eiid, String urnName) {
        return "E_" + siid + "_" + eiid + "_" + pascal(urnName);
    }

    public static String serviceIid(int siid, String urnName) {
        return "IID_" + siid + "_" + pascal(urnName);
    }

    public static String propertyIid(int siid, int piid, String urnName) {
        return "IID_" + siid + "_" + piid + "_" + pascal(urnName);
    }

    public static String actionIid(int siid, int aiid, String urnName) {
        return "IID_" + siid + "_" + aiid + "_" + pascal(urnName);
    }

    public static String eventIid(int siid, int eiid, String urnName) {
        return "IID_" + siid + "_" + eiid + "_" + pascal(urnName);
    }

    public static String productId(String organization, String model) {
        String org = (organization == null || organization.isEmpty()) ? "Device" : organization;
        String mdl = (model == null || model.isEmpty()) ? "" : model.replace("-", "").replace(".", "");
        return "Product_" + pascal(org) + (mdl.isEmpty() ? "" : "_" + mdl);
    }

    /**
     * urn.value() (int) -&gt; "0x00000005"
     *
     * @param value 类型码整数值
     * @return 8 位大写十六进制字面量，如 "0x00000005"
     */
    public static String typeCode(int value) {
        return String.format("0x%08X", value);
    }

    /**
     * DataFormat -&gt; 枚举名 FORMAT_*
     *
     * @param f 数据类型
     * @return 对应的 FORMAT_* 宏枚举名
     */
    public static String format(DataFormat f) {
        switch (f) {
            case BOOL:
                return "FORMAT_BOOL";
            case STRING:
                return "FORMAT_STRING";
            case FLOAT:
                return "FORMAT_FLOAT";
            case UINT8:
                return "FORMAT_UINT8";
            case UINT16:
                return "FORMAT_UINT16";
            case UINT32:
                return "FORMAT_UINT32";
            case INT8:
                return "FORMAT_INT8";
            case INT16:
                return "FORMAT_INT16";
            case INT32:
                return "FORMAT_INT32";
            case INT64:
                return "FORMAT_INT64";
            case HEX:
                return "FORMAT_HEX";
            case TLV8:
                return "FORMAT_TLV8";
            case COMBINATION:
                return "FORMAT_COMBINATION";
            case TIMESTAMP:
                return "FORMAT_TIMESTAMP";
            case BITMAP8:
                return "FORMAT_BITMAP8";
            case BITMAP16:
                return "FORMAT_BITMAP16";
            case BITMAP32:
                return "FORMAT_BITMAP32";
            default:
                return "FORMAT_UNDEFINED";
        }
    }

    /**
     * read/write/timed-write/notify/argument/scene -&gt; ACCESS_* 宏
     * （read-only 为 ACCESS_READ，组合位为 RW/RN/WN/RWN）
     *
     * @param writable   是否可写（包含 timed-write）
     * @param readable   是否可读
     * @param notifiable 是否可通知
     * @param argument   是否为参数
     * @param scene      是否为场景
     * @return ACCESS_* 宏表达式，各项全不可用时为 "0"
     */
    public static String access(boolean writable, boolean readable, boolean notifiable,
                                boolean argument, boolean scene) {
        return access(writable, readable, notifiable, argument, scene, false);
    }

    /**
     * read/write/timed-write/notify/argument/scene -&gt; ACCESS_* 宏
     *
     * @param writable   是否可写（包含 timed-write）
     * @param readable   是否可读
     * @param notifiable 是否可通知
     * @param argument   是否为参数
     * @param scene      是否为场景
     * @param timedWrite 是否为限时可写；true 时输出 ACCESS_TIMED_WRITE，不输出 ACCESS_WRITE
     * @return ACCESS_* 宏表达式，各项全不可用时为 "0"
     */
    public static String access(boolean writable, boolean readable, boolean notifiable,
                                boolean argument, boolean scene, boolean timedWrite) {
        String base;
        if (timedWrite) {
            if (readable && notifiable) {
                base = "ACCESS_RN";
            } else if (readable) {
                base = "ACCESS_READ";
            } else if (notifiable) {
                base = "ACCESS_NOTIFY";
            } else {
                base = "";
            }
        } else if (readable && writable && notifiable) {
            base = "ACCESS_RWN";
        } else if (readable && writable) {
            base = "ACCESS_RW";
        } else if (readable && notifiable) {
            base = "ACCESS_RN";
        } else if (writable && notifiable) {
            base = "ACCESS_WN";
        } else if (readable) {
            base = "ACCESS_READ";
        } else if (writable) {
            base = "ACCESS_WRITE";
        } else if (notifiable) {
            base = "ACCESS_NOTIFY";
        } else {
            base = "";
        }

        StringBuilder result = new StringBuilder();
        if (!base.isEmpty()) {
            result.append(base);
        }
        if (argument) {
            if (result.length() > 0) {
                result.append(" | ");
            }
            result.append("ACCESS_ARGUMENT");
        }
        if (scene) {
            if (result.length() > 0) {
                result.append(" | ");
            }
            result.append("ACCESS_SCENE");
        }
        if (timedWrite) {
            if (result.length() > 0) {
                result.append(" | ");
            }
            result.append("ACCESS_TIMED_WRITE");
        }
        return result.length() == 0 ? "0" : result.toString();
    }
}