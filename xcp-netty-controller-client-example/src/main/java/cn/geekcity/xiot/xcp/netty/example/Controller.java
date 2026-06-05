package cn.geekcity.xiot.xcp.netty.example;

import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.controller.XcpController;
import cn.geekcity.xiot.xcp.netty.controller.impl.XcpControllerOptions;
import cn.geekcity.xiot.xcp.netty.controller.impl.tcp.XcpControllerImpl;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.spec.error.IotError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Controller {

    private static final String TAG = "Controller";

    public static void main(String[] args) throws InterruptedException {
        System.out.println("hello, world!");

        final Logger logger = LoggerFactory.getLogger("test");
        XcpControllerOptions options = new XcpControllerOptions().setKeepAliveTimeSeconds(10);

        final XcpController controller = new XcpControllerImpl(logger, options);

        controller.addQueryHandler(GetProperties.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                GetProperties.Query q = (GetProperties.Query) value;
                System.out.println("XcpGetProperties: " + q.id());

                for (PropertyOperation property : q.properties()) {

                    switch (property.iid()) {
                        case 11:
                            property.value(true);
                            break;

                        default:
                            property.value("hello");
                            break;
                    }
                }

                controller.sendResult(q.result(q.properties()));
            }
        });

        controller.addQueryHandler(SetProperties.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                SetProperties.Query q = (SetProperties.Query) value;
                System.out.println("XcpSetProperties: " + q.id());

                for (PropertyOperation property : q.properties()) {
                    property.status(0);
                }

                controller.sendResult(q.result(q.properties()));
            }
        });

        controller.addQueryHandler(InvokeActions.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                InvokeActions.Query q = (InvokeActions.Query) value;
                System.out.println("XcpInvokeAction: " + q.id());
            }
        });

        controller.connect("127.0.0.0", 8888, new XcpCompletedHandler<Void>() {
            @Override
            public void onSucceeded(Void v) {
                logger.info("connect onSucceed");
            }

            @Override
            public void onFailed(IotError e) {
                logger.info("connect onFailed: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}