package cn.geekcity.xiot.spec.status;

/**
 * @author ouyang
 */
public interface Status {

    int UNDEFINED = -1;
    int COMPLETED = 0;
    int TO_BE_EXECUTE = 1;
    int INTERNAL_ERROR = -500;
    int ACCESS_KEY_INVALID = -501;
    int DEVICE_ID_NOT_EXIST = -502;
    int QUERY_NOT_SUPPORTED = -503;
    int TIMEOUT = -504;

    /**
     * FOR XCP DEVICE ENDPOINT VERIFY
     */
    int DEVICE_ID_INVALID = -100;
    int DEVICE_TYPE_INVALID = -101;
    int PUBLIC_KEY_NOT_FOUND = -102;
    int SIGNATURE_NOT_FOUND = -103;
    int VERSION_NOT_FOUND = -104;
    int AUTHENTICATION_NOT_FOUND = -105;
    int AUTHENTICATION_NOT_SUPPORTED = -106;
    int STATUS_INVALID = -107;
    int SIGNATURE_INVALID = -108;
    int CODEC_NOT_FOUND = -109;
    int CODEC_NOT_IMPLEMENTED = -110;
    int DEVICE_ALREADY_ONLINE = -111;

    /**
     * FOR OPERATION
     */
    int DEVICE_OFFLINE = -400;
    int AUTHENTICATION_FAILED = -401;
    int SERVICE_NOT_FOUND = -410;
    int PID_INVALID = -420;
    int PROPERTY_NOT_FOUND = -421;
    int PROPERTY_CANNOT_READ = -422;
    int PROPERTY_CANNOT_WRITE = -423;
    int PROPERTY_CANNOT_NOTIFY = -424;
    int PROPERTY_VALUE_INVALID = -425;
    int PROPERTY_VALUE_ERROR = -426;
    int DUPLICATE_PID = 427;
    int AID_INVALID = -430;
    int ACTION_NOT_FOUND = -431;
    int ACTION_IN_ERROR = -432;
    int ACTION_IN_VALUE_INVALID = -433;
    int ACTION_OUT_ERROR = -434;
    int ACTION_OUT_VALUE_INVALID = -435;
    int DUPLICATE_AID = 436;
    int EID_INVALID = -440;
    int EVENT_NOT_FOUND = -441;
    int EVENT_ARGUMENTS_ERROR = -442;
    int EVENT_ARGUMENTS_VALUE_ERROR = -443;

    /**
     * FOR C2C
     */
    int CLOUD_ERROR = -600;
    int CLOUD_NOT_AUTHORIZED = -601;
    int CLOUD_AUTHORIZATION_EXPIRED = -602;

    /**
     * FOR CONTROLLER
     */
    int OWNERSHIP_NOT_FOUND = -700;
    int NO_PERMISSION = -701;

    /**
     * FOR RULE
     */
    int RULE_ID_NOT_FOUND = -750;

    /**
     * FOR SPACE USER
     */
    int USER_ID_NOT_FOUND = -801;
}