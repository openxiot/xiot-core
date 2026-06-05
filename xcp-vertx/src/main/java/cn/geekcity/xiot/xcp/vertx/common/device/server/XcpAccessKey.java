package cn.geekcity.xiot.xcp.vertx.common.device.server;

import io.vertx.core.Future;

/**
 * @author ouyang
 */
public interface XcpAccessKey {

    /**
     * get access key
     * @param did device id
     * @return key
     */
    Future<String> get(String did);

    /**
     * set access key
     * @param stanzaId xcp stanza id
     * @param did device id
     * @param key access key
     * @return future
     */
    Future<Void> set(String stanzaId, String did, String key);
}
