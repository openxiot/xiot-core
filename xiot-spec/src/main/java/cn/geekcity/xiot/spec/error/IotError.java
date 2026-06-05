package cn.geekcity.xiot.spec.error;

import cn.geekcity.xiot.spec.status.Status;

public class IotError extends Exception {

    public static final IotError COMPLETED = new IotError(Status.COMPLETED, "completed");
    public static final IotError UNDEFINED = new IotError(Status.UNDEFINED, "undefined");
    public static final IotError TO_BE_EXECUTE = new IotError(Status.TO_BE_EXECUTE, "to be execute");

    public static final IotError INTERNAL_ERROR = new IotError(Status.INTERNAL_ERROR, "internal error");
    public static final IotError ACCESS_KEY_INVALID = new IotError(Status.ACCESS_KEY_INVALID, "accesskey invalid");
    public static final IotError DEVICE_ID_NOT_EXIST = new IotError(Status.DEVICE_ID_NOT_EXIST, "deviceId not exist");
    public static final IotError QUERY_NOT_SUPPORTED = new IotError(Status.QUERY_NOT_SUPPORTED, "query not supported");
    public static final IotError TIMEOUT = new IotError(Status.TIMEOUT, "timeout");

    /**
     * for xcp device endpoint verify
     */
    public static final IotError DEVICE_ID_INVALID = new IotError(Status.DEVICE_ID_INVALID, "deviceId invalid");
    public static final IotError DEVICE_TYPE_INVALID = new IotError(Status.DEVICE_TYPE_INVALID, "device type invalid");
    public static final IotError PUBLIC_KEY_NOT_FOUND = new IotError(Status.PUBLIC_KEY_NOT_FOUND, "publickey not found");
    public static final IotError SIGNATURE_NOT_FOUND = new IotError(Status.SIGNATURE_NOT_FOUND, "signature not found");
    public static final IotError VERSION_NOT_FOUND = new IotError(Status.VERSION_NOT_FOUND, "version not found");
    public static final IotError AUTHENTICATION_NOT_FOUND = new IotError(Status.AUTHENTICATION_NOT_FOUND, "authentication not found");
    public static final IotError AUTHENTICATION_NOT_SUPPORTED = new IotError(Status.AUTHENTICATION_NOT_SUPPORTED, "authentication not supported");
    public static final IotError STATUS_INVALID = new IotError(Status.STATUS_INVALID, "status invalid");
    public static final IotError SIGNATURE_INVALID = new IotError(Status.SIGNATURE_INVALID, "signature invalid");
    public static final IotError CODEC_NOT_FOUND = new IotError(Status.CODEC_NOT_FOUND, "codec not found");
    public static final IotError CODEC_NOT_IMPLEMENTED = new IotError(Status.CODEC_NOT_IMPLEMENTED, "codec not implemented");
    public static final IotError DEVICE_ALREADY_ONLINE = new IotError(Status.DEVICE_ALREADY_ONLINE, "device already online");

    /**
     * for operation
     */
    public static final IotError DEVICE_OFFLINE = new IotError(Status.DEVICE_OFFLINE, "device offline");
    public static final IotError AUTHENTICATION_FAILED = new IotError(Status.AUTHENTICATION_FAILED, "authentication failed");
    public static final IotError SERVICE_NOT_FOUND = new IotError(Status.SERVICE_NOT_FOUND, "service not found");
    public static final IotError PID_INVALID = new IotError(Status.PID_INVALID, "pid invalid");
    public static final IotError PROPERTY_NOT_FOUND = new IotError(Status.PROPERTY_NOT_FOUND, "property not found");
    public static final IotError PROPERTY_CANNOT_READ = new IotError(Status.PROPERTY_CANNOT_READ, "property cannot read");
    public static final IotError PROPERTY_CANNOT_WRITE = new IotError(Status.PROPERTY_CANNOT_WRITE, "property cannot write");
    public static final IotError PROPERTY_CANNOT_NOTIFY = new IotError(Status.PROPERTY_CANNOT_NOTIFY, "property cannot notify");
    public static final IotError PROPERTY_VALUE_INVALID = new IotError(Status.PROPERTY_VALUE_INVALID, "property value invalid");
    public static final IotError PROPERTY_VALUE_ERROR = new IotError(Status.PROPERTY_VALUE_ERROR, "property value error");
    public static final IotError DUPLICATE_PID = new IotError(Status.DUPLICATE_PID, "duplicate pid");
    public static final IotError AID_INVALID = new IotError(Status.AID_INVALID, "aid invalid");
    public static final IotError ACTION_NOT_FOUND = new IotError(Status.ACTION_NOT_FOUND, "action not found");
    public static final IotError ACTION_IN_ERROR = new IotError(Status.ACTION_IN_ERROR, "action in error");
    public static final IotError ACTION_IN_VALUE_INVALID = new IotError(Status.ACTION_IN_VALUE_INVALID, "action in value invalid");
    public static final IotError ACTION_OUT_ERROR = new IotError(Status.ACTION_OUT_ERROR, "action out error");
    public static final IotError ACTION_OUT_VALUE_INVALID = new IotError(Status.ACTION_OUT_VALUE_INVALID, "action out value invalid");
    public static final IotError DUPLICATE_AID = new IotError(Status.DUPLICATE_AID, "duplicate aid");
    public static final IotError EID_INVALID = new IotError(Status.EID_INVALID, "eid invalid");
    public static final IotError EVENT_NOT_FOUND = new IotError(Status.EVENT_NOT_FOUND, "event not found");
    public static final IotError EVENT_ARGUMENTS_ERROR = new IotError(Status.EVENT_ARGUMENTS_ERROR, "event arguments error");
    public static final IotError EVENT_ARGUMENTS_VALUE_ERROR = new IotError(Status.EVENT_ARGUMENTS_VALUE_ERROR, "event arguments value error");

    /**
     * for c2c
     */
    public static final IotError CLOUD_ERROR = new IotError(Status.CLOUD_ERROR, "cloud error");
    public static final IotError CLOUD_NOT_AUTHORIZED = new IotError(Status.CLOUD_NOT_AUTHORIZED, "cloud not authorized");
    public static final IotError CLOUD_AUTHORIZATION_EXPIRED = new IotError(Status.CLOUD_AUTHORIZATION_EXPIRED, "CLOUD_AUTHORIZATION_EXPIRED");

    /**
     * for controller
     */
    public static final IotError OWNERSHIP_NOT_FOUND = new IotError(Status.OWNERSHIP_NOT_FOUND, "ownership not found");

    private final int status;
    private String description;

    public IotError(int status, String description) {
        this.status = status;
        this.description = description;
    }

    public int status() {
        return status;
    }

    public String description() {
        return description;
    }

    public IotError description(String description) {
        this.description = description;
        return this;
    }

    @Override
    public String toString() {
        return "IotError{" +
                "status=" + status +
                ", description='" + description + '\'' +
                '}';
    }
}