package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.basic.ByebyeCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.basic.HelloCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.basic.PingCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.key.GetAccessKeyCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.key.SetAccessKeyCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager.*;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify.ChildrenAddedCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify.ChildrenRemovedCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify.EventOccurredCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.notify.PropertiesChangedCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.verify.keypair.InitializeCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.verify.keypair.VerifyFinishCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.verify.keypair.VerifyStartCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.other.config.GetConfigurationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.other.config.SetConfigurationCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.manager.AddOwnerCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.manager.GetOwnersCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.manager.RemoveOwnerCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.notify.OwnershipDisclaimedCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.owner.notify.OwnershipTakenCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.user.SetUserEventFilterCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.message.device.DeviceMessageCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.message.owner.OwnerMessageCodec;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Hello;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.GetAccessKey;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.SetAccessKey;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.*;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.ChildrenAdded;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.ChildrenRemoved;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.EventOccurred;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.PropertiesChanged;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.xcp.stanza.iq.other.config.GetConfiguration;
import cn.geekcity.xiot.xcp.stanza.iq.other.config.SetConfiguration;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.AddOwner;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.GetOwners;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.RemoveOwner;
import cn.geekcity.xiot.xcp.stanza.iq.owner.notify.OwnershipDisclaimed;
import cn.geekcity.xiot.xcp.stanza.iq.owner.notify.OwnershipTaken;
import cn.geekcity.xiot.xcp.stanza.iq.user.SetUserEventFilter;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;
import cn.geekcity.xiot.xcp.stanza.message.owner.OwnerMessage;

public final class StanzaCodecInitializer {

    public static void init(StanzaCodec codec) {
        // basic
        codec.IQCodecs().put(Hello.METHOD, new HelloCodec());
        codec.IQCodecs().put(Byebye.METHOD, new ByebyeCodec());
        codec.IQCodecs().put(Ping.METHOD, new PingCodec());

        // device:control
        codec.IQCodecs().put(GetProperty.METHOD, new GetPropertyCodec());
        codec.IQCodecs().put(GetProperties.METHOD, new GetPropertiesCodec());
        codec.IQCodecs().put(SetProperty.METHOD, new SetPropertyCodec());
        codec.IQCodecs().put(SetProperties.METHOD, new SetPropertiesCodec());
        codec.IQCodecs().put(InvokeAction.METHOD, new InvokeActionCodec());
        codec.IQCodecs().put(InvokeActions.METHOD, new InvokeActionsCodec());

        // device:key
        codec.IQCodecs().put(GetAccessKey.METHOD, new GetAccessKeyCodec());
        codec.IQCodecs().put(SetAccessKey.METHOD, new SetAccessKeyCodec());

        // device:manager
        codec.IQCodecs().put(GetChildren.METHOD, new GetChildrenCodec());
        codec.IQCodecs().put(GetDevices.METHOD, new GetDevicesCodec());
        codec.IQCodecs().put(GetShadow.METHOD, new GetShadowCodec());
        codec.IQCodecs().put(GetShadows.METHOD, new GetShadowsCodec());
        codec.IQCodecs().put(GetSummary.METHOD, new GetSummaryCodec());
        codec.IQCodecs().put(GetSummaries.METHOD, new GetSummariesCodec());

        // device:notify
        codec.IQCodecs().put(PropertiesChanged.METHOD, new PropertiesChangedCodec());
        codec.IQCodecs().put(EventOccurred.METHOD, new EventOccurredCodec());
        codec.IQCodecs().put(ChildrenAdded.METHOD, new ChildrenAddedCodec());
        codec.IQCodecs().put(ChildrenRemoved.METHOD, new ChildrenRemovedCodec());

        // device:verify
        codec.IQCodecs().put(Initialize.METHOD, new InitializeCodec());
        codec.IQCodecs().put(VerifyStart.METHOD, new VerifyStartCodec());
        codec.IQCodecs().put(VerifyFinish.METHOD, new VerifyFinishCodec());

        // other
        codec.IQCodecs().put(GetConfiguration.METHOD, new GetConfigurationCodec());
        codec.IQCodecs().put(SetConfiguration.METHOD, new SetConfigurationCodec());

        // owner
        codec.IQCodecs().put(GetOwners.METHOD, new GetOwnersCodec());
        codec.IQCodecs().put(AddOwner.METHOD, new AddOwnerCodec());
        codec.IQCodecs().put(RemoveOwner.METHOD, new RemoveOwnerCodec());
        codec.IQCodecs().put(OwnershipTaken.METHOD, new OwnershipTakenCodec());
        codec.IQCodecs().put(OwnershipDisclaimed.METHOD, new OwnershipDisclaimedCodec());

//        codec.IQCodecs().put(TakeOwnership.METHOD, new TakeOwnershipCodec());
//        codec.IQCodecs().put(Authentication.METHOD, new AuthenticationCodec());

        // user
        codec.IQCodecs().put(SetUserEventFilter.METHOD, new SetUserEventFilterCodec());

        // message
        codec.MessageCodecs().put(DeviceMessage.TOPIC, new DeviceMessageCodec());
        codec.MessageCodecs().put(OwnerMessage.TOPIC, new OwnerMessageCodec());
    }
}
