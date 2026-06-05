package cn.geekcity.xiot.xcp.vertx.common.device.server.impl;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.utils.future.FutureMerger;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetDevices;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetSummary;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpoint;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpointHandler;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpointManager;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.*;
import java.util.stream.Collectors;

public class XcpDeviceEndpointManagerImpl implements XcpDeviceEndpointManager {

    private static final String TAG = XcpDeviceEndpointManagerImpl.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private final Map<String, XcpDeviceEndpoint> endpoints = new HashMap<>();
    private final Map<String, String> devices = new HashMap<>();
    private XcpDeviceEndpointHandler next;

    public XcpDeviceEndpointManagerImpl() {
    }

    @Override
    public void handler(XcpDeviceEndpointHandler handler) {
        this.next = handler;
    }

    @Override
    public void close() {
        endpoints.forEach((id, endpoint) -> onChildrenInactive(endpoint, endpoint.root(), ""));
        endpoints.clear();
        devices.clear();
    }

    @Override
    public void send(String did, Message<? extends Notice> message) {
        String endpointId = devices.get(did);
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.send(message);
            } else {
                logger.error("endpoint not found: " + endpointId);
            }
        } else {
            logger.error("endpointId not found: " + did);
        }
    }

    @Override
    public Collection<XcpDeviceEndpoint> getEndpoints() {
        return endpoints.values();
    }

    @Override
    public List<Shadow> getShadow(String did) {
        String endpointId = devices.get(did);
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                return endpoint.root().getShadow(did);
            } else {
                logger.error("endpoint not found: " + endpointId);
            }
        } else {
            logger.error("endpointId not found: " + did);
        }

        return Collections.emptyList();
    }

    @Override
    public Future<IQ> getProperties(GetProperties.Query query) {
        Promise<IQ> promise = Promise.promise();

        Map<String, List<PropertyOperation>> x = new HashMap<>();
        for (PropertyOperation property : query.properties().stream().distinct().collect(Collectors.toList())) {
            List<PropertyOperation> properties = x.computeIfAbsent(property.did(), k -> new ArrayList<>());
            properties.add(property);
        }

        List<Future<List<PropertyOperation>>> futures = new ArrayList<>();
        x.forEach((did, properties) -> futures.add(getProperties(did, properties, query.id() + "#" + did)));

        FutureMerger.mergeList(futures)
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        promise.complete(query.result(ar.result()));
                    } else {
                        promise.fail(ar.cause());
                    }
                });

        return promise.future();
    }

    @Override
    public Future<IQ> invokeActions(InvokeActions.Query query) {
        Promise<IQ> promise = Promise.promise();

        Map<String, List<ActionOperation>> x = new HashMap<>();
        for (ActionOperation action : query.actions().stream().distinct().collect(Collectors.toList())) {
            List<ActionOperation> actions = x.computeIfAbsent(action.did(), k -> new ArrayList<>());
            actions.add(action);
        }

        List<Future<List<ActionOperation>>> futures = new ArrayList<>();
        x.forEach((did, actions) -> futures.add(invokeActions(did, actions, query.id() + "#" + did)));

        FutureMerger.mergeList(futures)
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        promise.complete(query.result(ar.result()));
                    } else {
                        promise.fail(ar.cause());
                    }
                });

        return promise.future();
    }

    @Override
    public Future<IQ> setProperties(SetProperties.Query query) {
        Promise<IQ> promise = Promise.promise();

        Map<String, List<PropertyOperation>> x = new HashMap<>();

        for (PropertyOperation property : query.properties().stream().distinct().collect(Collectors.toList())) {
            List<PropertyOperation> properties = x.computeIfAbsent(property.did(), k -> new ArrayList<>());
            properties.add(property);
        }

        List<Future<List<PropertyOperation>>> futures = new ArrayList<>();
        x.forEach((did, properties) -> futures.add(setProperties(did, properties, query.id() + "#" + did)));

        FutureMerger.mergeList(futures)
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        promise.complete(query.result(ar.result()));
                    } else {
                        promise.fail(ar.cause());
                    }
                });

        return promise.future();
    }

    @Override
    public Future<IQ> getProperty(GetProperty.Query query) {
        return getProperty(query.property(), query.id()).map(query::result);
    }

    @Override
    public Future<IQ> setProperty(SetProperty.Query query) {
        return setProperty(query.property(), query.id()).map(query::result);
    }

    @Override
    public Future<IQ> invokeAction(InvokeAction.Query query) {
        return invokeAction(query.action(), query.id()).map(query::result);
    }

//    @Override
//    public Future<Void> preActive(XcpDeviceEndpoint endpoint, String did) {
//        if (this.devices.containsKey(did)) {
//            return Future.failedFuture("device already on this accesspoint");
//        }
//
//        if (next != null) {
//            return next.preActive(endpoint, did);
//        } else {
//            return Future.failedFuture("not implemented!");
//        }
//    }

    @Override
    public Future<Void> onActive(XcpDeviceEndpoint endpoint) {
        logger.info("onActive: " + endpoint.deviceId());

        // save: <endpointId, endpoint> => endpoints
        logger.info(String.format("add endpoint (%s)", endpoint.id()));
        endpoints.put(endpoint.id(), endpoint);

        // save: <did, endpointId> => devices
        save(endpoint.id(), endpoint.root());

        // 修正根设备的在线时间。
        endpoint.root().summary().lastOnline(new Date());

        if (next != null) {
            return next.onActive(endpoint);
        }

        return Future.succeededFuture();
    }

    @Override
    public void onInactive(XcpDeviceEndpoint endpoint) {
        if (endpoint.root() == null) {
            return;
        }

        logger.info("onInactive: " + endpoint.deviceId());

        // remove endpoint
        logger.info(String.format("remove endpoint (%s)", endpoint.id()));
        endpoints.remove(endpoint.id());

        // remove root from devices
        remove(endpoint.root());

        // 修正设备的离线时间
        endpoint.root().summary().lastOffline(new Date());

        // call handler
        if (next != null) {
            next.onInactive(endpoint);
        }
    }

    @Override
    public Future<Void> onChildrenActive(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {
        logger.info(String.format("onRootActive: %s, children: %d", endpoint.root().did(), children.size()));

        for (DeviceImage child : children) {
            if (child.summary().online()) {
                // 修正子设备的在线时间，以设备为准，如果设备未上报时间字段，则服务端会自动补充。
                if (child.summary().lastOnline() == null) {
                    child.summary().lastOnline(new Date());
                }
            } else {
                // 修正子设备的离线时间，以设备为准，如果设备未上报时间字段，则服务端会自动补充。
                if (child.summary().lastOffline() == null) {
                    child.summary().lastOffline(new Date());
                }
            }
        }

        if (next != null) {
            save(endpoint.id(), children);
            return next.onChildrenActive(endpoint, children, stanzaId);
        } else {
            return Future.failedFuture("not implemented!");
        }
    }

    @Override
    public Future<Void> onChildrenInactive(XcpDeviceEndpoint endpoint, DeviceImage root, String stanzaId) {
        String did = root == null ? "null" : root.did();
        logger.info("onChildrenInactive: " + did);

        if (next != null) {
            return next.onChildrenInactive(endpoint, endpoint.root(), stanzaId);
        } else {
            return Future.failedFuture("not implemented!");
        }
    }

    @Override
    public void online(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId) {
        logger.info(String.format("online: %s %s", device.did(), device.type()));

        // 修正设备的在线时间，以设备为准，如果设备未上报时间字段，则服务端会自动补充。
        if (device.summary().lastOnline() == null) {
            device.summary().lastOnline(new Date());
        }

        if (next != null) {
            if (!endpoint.connected()) {
                this.onInactive(endpoint);
            }
            next.online(endpoint, device, stanzaId);
        }
    }

    @Override
    public void offline(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId) {
        logger.info(String.format("offline: %s %s", device.did(), device.type()));

        // 修正设备的离线时间，以设备为准，如果设备未上报时间字段，则服务端会自动补充。
        if (device.summary().lastOffline() == null) {
            device.summary().lastOffline(new Date());
        }

        if (next != null) {
            next.offline(endpoint, device, stanzaId);
        }
    }

    @Override
    public void onChildrenAdded(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {
        logger.info("onChildrenAdded: " + children.size());

        for (DeviceImage child : children) {
            if (child.summary().online()) {
                // 修正子设备的在线时间，以设备为准，如果设备未上报时间字段，则服务端会自动补充。
                if (child.summary().lastOnline() == null) {
                    child.summary().lastOnline(new Date());
                }
            }
        }

        if (next != null) {
            save(endpoint.id(), children);
            next.onChildrenAdded(endpoint, children, stanzaId);
        }
    }

    @Override
    public void onChildrenRemoved(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {
        logger.info("onChildrenRemoved: " + children.size());
        if (next != null) {
            remove(children);
            next.onChildrenRemoved(endpoint, children, stanzaId);
        }
    }

    @Override
    public void onPropertiesChanged(XcpDeviceEndpoint endpoint, List<PropertyOperation> properties, String stanzaId) {
        logger.info("onPropertiesChanged");
        if (next != null) {
            next.onPropertiesChanged(endpoint, properties, stanzaId);
        }
    }

    @Override
    public void onEventOccurred(XcpDeviceEndpoint endpoint, EventOperation event, String stanzaId) {
        logger.info("onEventOccurred");
        if (next != null) {
            next.onEventOccurred(endpoint, event, stanzaId);
        }
    }

    @Override
    public void onSummaryChanged(XcpDeviceEndpoint endpoint, String did, Summary summary, String stanzaId) {
        logger.info(String.format("onSummaryChanged: %s %s", did, SummaryCodec.encode(summary)));

        // 修正设备的在线时间和离线时间，以设备为准，如果设备未上报时间字段，则服务端会自动补充。
        if (summary.online()) {
            if (summary.lastOnline() == null) {
                summary.lastOnline(new Date());
            }
        } else {
            if (summary.lastOffline() == null) {
                summary.lastOffline(new Date());
            }
        }

        if (next != null) {
            next.onSummaryChanged(endpoint, did, summary, stanzaId);
        }
    }

    @Override
    public void onAccessKeyChanged(XcpDeviceEndpoint endpoint, String did, String accessKey, String stanzaId) {
        logger.info(String.format("onAccessKeyChanged: %s %s", did, accessKey));
        if (next != null) {
            next.onAccessKeyChanged(endpoint, did, accessKey, stanzaId);
        }
    }

    private void save(String endpointId, List<DeviceImage> list) {
        for (DeviceImage device : list) {
            save(endpointId, device);
        }
    }

    private void save(String endpointId, DeviceImage device) {
        logger.info(String.format("save, did %s on endpoint(%s)", device.did(), endpointId));
        devices.put(device.did(), endpointId);
        for (DeviceImage child : device.children().values()) {
            save(endpointId, child);
        }
    }

    private void remove(List<DeviceImage> list) {
        for (DeviceImage device : list) {
            remove(device);
        }
    }

    private void remove(DeviceImage device) {
        logger.info("remove, did: " + device.did());
        devices.remove(device.did());
        for (DeviceImage child : device.children().values()) {
            remove(child);
        }
    }

    private Future<IQ> onGetDevices(IQQuery param) {
        Promise<IQ> promise = Promise.promise();

        GetDevices.Query query = (GetDevices.Query) param;
        promise.complete(query.result(getAllDevices()));

        return promise.future();
    }

    private Future<IQ> onGetSummary(IQQuery param) {
        GetSummary.Query query = (GetSummary.Query) param;
        String did = query.did();

        String endpointId = devices.get(did);
        if (endpointId == null) {
            return Future.succeededFuture(query.error(Status.DEVICE_ID_NOT_EXIST, "device not found"));
        }

        XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
        if (endpoint == null) {
            return Future.succeededFuture(query.error(Status.INTERNAL_ERROR, "endpoint not found: " + endpointId));
        }

        DeviceImage device = endpoint.root().getNode(did);
        if (device == null) {
            return Future.succeededFuture(query.error(Status.INTERNAL_ERROR, "device in root: " + endpoint.root().did()));
        }

        return Future.succeededFuture(query.result(device.summary()));
    }

    private List<Device> getAllDevices() {
        List<Device> list = new ArrayList<>();

        for (XcpDeviceEndpoint deviceEndpoint : endpoints.values()) {
            list.addAll(getAllChildren(deviceEndpoint.root()));
        }

        return list;
    }

    private List<Device> getAllChildren(DeviceImage device) {
        List<Device> list = new ArrayList<>();

        list.add(new Device(device.did()).summary(device.summary()));

        for (DeviceImage child : device.children().values()) {
            list.addAll(getAllChildren(child));
        }

        return list;
    }

    private Future<List<PropertyOperation>> getProperties(String did, List<PropertyOperation> properties, String stanzaId) {
        Promise<List<PropertyOperation>> promise = Promise.promise();

        String endpointId = devices.get(did);
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.getProperties(stanzaId, properties)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete(ar.result());
                            } else {
                                Throwable t = ar.cause();
                                if (t instanceof IotError) {
                                    IotError e = (IotError) t;
                                    properties.forEach(x -> x.status(e.status()).description(e.description()));
                                } else {
                                    properties.forEach(x -> x.status(Status.INTERNAL_ERROR).description("getProperties failed on XcpDeviceEndpoint: " + ar.cause().toString()));
                                }

                                promise.complete(properties);
                            }
                        });
            } else {
                properties.forEach(x -> x.status(Status.INTERNAL_ERROR).description("endpoint not found on XcpServer"));
                promise.complete(properties);
            }
        } else {
            JsonArray array = new JsonArray(devices.entrySet().stream()
                    .map(x -> new JsonObject().put("did", x.getKey()).put("endpointId", x.getValue()))
                    .collect(Collectors.toList()));

            logger.info(did + " not found in: " + array.encode());

            properties.forEach(x -> x.status(Status.DEVICE_ID_NOT_EXIST).description("device not found on XcpServer"));
            promise.complete(properties);
        }

        return promise.future();
    }

    private Future<List<PropertyOperation>> setProperties(String did, List<PropertyOperation> properties, String stanzaId) {
        Promise<List<PropertyOperation>> promise = Promise.promise();

        String endpointId = devices.get(did);
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.setProperties(stanzaId, properties)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete(ar.result());
                            } else {
                                Throwable t = ar.cause();
                                if (t instanceof IotError) {
                                    IotError e = (IotError) t;
                                    properties.forEach(x -> x.status(e.status()).description(e.description()));
                                } else {
                                    properties.forEach(x -> x.status(Status.INTERNAL_ERROR).description("setProperties failed on XcpDeviceEndpoint: " + ar.cause().toString()));
                                }

                                promise.complete(properties);
                            }
                        });
            } else {
                properties.forEach(x -> x.status(Status.INTERNAL_ERROR).description("endpoint not found on XcpServer"));
                promise.complete(properties);
            }
        } else {
            properties.forEach(x -> x.status(Status.DEVICE_ID_NOT_EXIST).description("device not found on XcpServer"));
            promise.complete(properties);
        }

        return promise.future();
    }

    private Future<List<ActionOperation>> invokeActions(String did, List<ActionOperation> actions, String stanzaId) {
        Promise<List<ActionOperation>> promise = Promise.promise();

        String endpointId = devices.get(did);
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.invokeActions(stanzaId, actions)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete(ar.result());
                            } else {
                                Throwable t = ar.cause();
                                if (t instanceof IotError) {
                                    IotError e = (IotError) t;
                                    actions.forEach(x -> x.status(e.status()).description(e.description()));
                                } else {
                                    actions.forEach(x -> x.status(Status.INTERNAL_ERROR).description("invokeActions failed on XcpDeviceEndpoint: " + ar.cause().toString()));
                                }

                                promise.complete(actions);
                            }
                        });
            } else {
                actions.forEach(x -> x.status(Status.INTERNAL_ERROR).description("endpoint not found on XcpServer"));
                promise.complete(actions);
            }
        } else {
            actions.forEach(x -> x.status(Status.DEVICE_ID_NOT_EXIST).description("device not found on XcpServer"));
            promise.complete(actions);
        }

        return promise.future();
    }

    private Future<PropertyOperation> getProperty(PropertyOperation property, String stanzaId) {
        Promise<PropertyOperation> promise = Promise.promise();

        String endpointId = devices.get(property.did());
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.getProperty(stanzaId, property)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete(ar.result());
                            } else {
                                Throwable t = ar.cause();
                                if (t instanceof IotError) {
                                    property.error((IotError) t);
                                } else {
                                    property.status(Status.INTERNAL_ERROR, "getProperty failed on XcpDeviceEndpoint: " + ar.cause().toString());
                                }

                                promise.complete(property);
                            }
                        });
            } else {
                property.status(Status.INTERNAL_ERROR, "endpoint not found on XcpServer");
                promise.complete(property);
            }
        } else {
            JsonArray array = new JsonArray(devices.entrySet().stream()
                    .map(x -> new JsonObject().put("did", x.getKey()).put("endpointId", x.getValue()))
                    .collect(Collectors.toList()));
            logger.info(property.did() + " not found in: " + array.encode());
            property.status(Status.DEVICE_ID_NOT_EXIST, "device not found on XcpServer");
            promise.complete(property);
        }

        return promise.future();
    }

    private Future<PropertyOperation> setProperty(PropertyOperation property, String stanzaId) {
        Promise<PropertyOperation> promise = Promise.promise();

        String endpointId = devices.get(property.did());
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.setProperty(stanzaId, property)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete(ar.result());
                            } else {
                                Throwable t = ar.cause();
                                if (t instanceof IotError) {
                                    property.error((IotError) t);
                                } else {
                                    property.status(Status.INTERNAL_ERROR, "setProperty failed on XcpDeviceEndpoint: " + ar.cause().toString());
                                }

                                promise.complete(property);
                            }
                        });
            } else {
                property.status(Status.INTERNAL_ERROR, "endpoint not found on XcpServer");
                promise.complete(property);
            }
        } else {
            JsonArray array = new JsonArray(devices.entrySet().stream()
                    .map(x -> new JsonObject().put("did", x.getKey()).put("endpointId", x.getValue()))
                    .collect(Collectors.toList()));
            logger.info(property.did() + " not found in: " + array.encode());
            property.status(Status.DEVICE_ID_NOT_EXIST, "device not found on XcpServer");
            promise.complete(property);
        }

        return promise.future();
    }

    private Future<ActionOperation> invokeAction(ActionOperation action, String stanzaId) {
        Promise<ActionOperation> promise = Promise.promise();

        String endpointId = devices.get(action.did());
        if (endpointId != null) {
            XcpDeviceEndpoint endpoint = endpoints.get(endpointId);
            if (endpoint != null) {
                endpoint.invokeAction(stanzaId, action)
                        .onComplete(ar -> {
                            if (ar.succeeded()) {
                                promise.complete(ar.result());
                            } else {
                                Throwable t = ar.cause();
                                if (t instanceof IotError) {
                                    action.error((IotError) t);
                                } else {
                                    action.status(Status.INTERNAL_ERROR, "invokeAction failed on XcpDeviceEndpoint: " + ar.cause().toString());
                                }

                                promise.complete(action);
                            }
                        });
            } else {
                action.status(Status.INTERNAL_ERROR, "endpoint not found on XcpServer");
                promise.complete(action);
            }
        } else {
            JsonArray array = new JsonArray(devices.entrySet().stream()
                    .map(x -> new JsonObject().put("did", x.getKey()).put("endpointId", x.getValue()))
                    .collect(Collectors.toList()));
            logger.info(action.did() + " not found in: " + array.encode());
            action.status(Status.DEVICE_ID_NOT_EXIST).description("device not found on XcpServer");
            promise.complete(action);
        }

        return promise.future();
    }
}
