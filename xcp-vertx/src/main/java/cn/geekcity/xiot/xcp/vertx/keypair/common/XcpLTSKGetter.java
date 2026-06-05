package cn.geekcity.xiot.xcp.vertx.keypair.common;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;

public interface XcpLTSKGetter {

    Ed25519Keypair getKeypair(String deviceId);

    Ed25519Keypair getKeypair(DeviceType deviceType);
}
