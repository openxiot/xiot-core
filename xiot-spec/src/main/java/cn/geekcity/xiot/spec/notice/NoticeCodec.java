package cn.geekcity.xiot.spec.notice;

/**
 * @author ouyang
 */
public abstract class NoticeCodec<T extends Notice, K> {

    /**
     * main type of event
     * @return type
     */
    public abstract String mainType();

    /**
     * encode event to Object
     * @param event event
     * @return Object
     */
    public abstract K encode(T event);

    /**
     * encode Object to event
     * @param subType subType of event
     * @param object Object
     * @return event
     */
    public abstract T decode(String subType, K object);

    /**
     * encode event to Object: for XcpEvent
     * @param event event
     * @return Object
     */
    public abstract K encodeWithType(T event);

    /**
     * decode Object: for XcpEvent
     * @param object object value
     * @return event
     */
    public abstract T decode(K object);
}
