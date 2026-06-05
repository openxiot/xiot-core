package cn.geekcity.xiot.utils.nameserver;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

import io.netty.resolver.dns.DefaultDnsServerAddressStreamProvider;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonArray;

public final class NameServer {

    private static final String TAG = NameServer.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);

    private NameServer() {
    }

    public static List<String> getNameServers() {
        List<InetSocketAddress> nameServers = DefaultDnsServerAddressStreamProvider.defaultAddressList();

        List<String> reachableNameServers = new ArrayList<>();
        for (InetSocketAddress nameServer : nameServers) {
            reachableNameServers.add(nameServer.getAddress().getHostAddress());
        }

        logger.info("reachableNameServers: " + new JsonArray(reachableNameServers));

        return reachableNameServers;
    }
}
