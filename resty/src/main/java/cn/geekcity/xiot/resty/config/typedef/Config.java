package cn.geekcity.xiot.resty.config.typedef;

import cn.geekcity.xiot.resty.config.typedef.proxy.ProxyConfig;
import cn.geekcity.xiot.resty.config.typedef.web.WebConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.BackendConfig;

import java.util.Map;

public class Config {

    public static final String FILE = "./config.json";

    private final Map<String, ProxyConfig> proxies;
    private final Map<String, BackendConfig> backends;
    private final Map<String, WebConfig> webs;

    public Config(
            Map<String, ProxyConfig> proxies,
            Map<String, BackendConfig> backends,
            Map<String, WebConfig> webs
    ) {
        this.proxies = proxies;
        this.backends = backends;
        this.webs = webs;
    }

    public Map<String, ProxyConfig> proxies() {
        return proxies;
    }

    public Map<String, BackendConfig> backends() {
        return backends;
    }

    public Map<String, WebConfig> webs() {
        return webs;
    }
}
