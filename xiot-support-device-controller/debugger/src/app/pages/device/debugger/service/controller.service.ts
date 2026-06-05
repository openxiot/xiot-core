import {Injectable} from '@angular/core';
import {
  DeviceNotice,
  PropertyID,
  PropertyOperation,
  DeviceController,
  DeviceNoticeType,
  DevicePropertiesChanged,
  DevicePropertyChanged,
  DeviceEventOccurred
} from '@gkct/xiot-core-spec-ts';
import {
  Message,
  QueryGetProperties,
  QueryPing,
  ResultGetProperties,
  StanzaCodec,
  XcpController
} from '@gkct/xiot-core-xcp-ts';

import {ControllerStatus} from './controller.status';
import XcpControllerImpl from "./client/XcpControllerImpl";

@Injectable()
export class ControllerService {
  test!: string;
  device!: DeviceController;
  status: ControllerStatus = ControllerStatus.UNINITIALIZED;

  private client!: XcpController;
  private timer: any = null;

  constructor() {
  }

  initialize(controller: DeviceController): void {
    console.log('ControllerService.initialize');

    if (!this.uninitialized()) {
      this.disconnect();
      this.status = ControllerStatus.UNINITIALIZED;
    }

    this.test = 'this is a aaa';
    this.status = ControllerStatus.INITIALIZING;

    this.client = new XcpControllerImpl(new StanzaCodec());
    this.client.addMessageHandler("urn:xiot:device", message => this.onMessage(message));
    this.client.addDisconnectHandler(() => this.onDisconnect());

    this.device = controller;
    this.device.setOperator(
      (property => this.client.setProperty(property)),
      (action => this.client.invokeAction(action))
    );

    this.status = ControllerStatus.INITIALIZED;
    this.status = ControllerStatus.DISCONNECTED;
  }

  async connect(host: string, port: number, uri: string): Promise<void> {
    this.checkClient();
    this.status = ControllerStatus.CONNECTING;
    let x = await this.client.connect(host, port, uri);
    console.log('connect to controller server ok!');
    this.status = ControllerStatus.CONNECTED;

    if (this.timer == null) {
      this.timer = setInterval(() => this.doKeepalive(), 1000 * 30);
    }

    const properties = await this.getShadows();
    this.device.handlePropertiesChanged(properties);

    return x;
  }

  disconnect(): void {
    if (this.client == null) {
      return;
    }

    console.log('disconnect');
    this.status = ControllerStatus.DISCONNECTING;
    if (this.timer != null) {
      clearInterval(this.timer);
      this.timer = null;
    }
    this.status = ControllerStatus.DISCONNECTED;
    return this.client.disconnect();
  }

  private onMessage(message: Message<DeviceNotice>): void {
    console.log("onMessage: " + message.payload.subType());

    switch (message.payload.subType()) {
      case DeviceNoticeType.PROPERTIES_CHANGED:
        this.onPropertiesChanged(message.payload)
        break;

      case DeviceNoticeType.PROPERTY_CHANGED:
        this.onPropertyChanged(message.payload)
        break;

      case DeviceNoticeType.EVENT_OCCURRED:
        this.onEventOccurred(message.payload)
        break;

      default:
        break;
    }
  }

  private onPropertiesChanged(payload: DeviceNotice) {
    console.log("onPropertiesChanged");

    if (payload instanceof DevicePropertiesChanged) {
      this.device.handlePropertiesChanged(payload.properties)
    } else {
      console.log("invalid payload: " + typeof payload);
    }
  }

  private onPropertyChanged(payload: DeviceNotice) {
    console.log("onPropertiesChanged");

    if (payload instanceof DevicePropertyChanged) {
      this.device.handlePropertyChanged(payload.property);
    } else {
      console.log("invalid payload: " + typeof payload);
    }
  }

  private onEventOccurred(payload: DeviceNotice) {
    console.log("onPropertiesChanged");

    if (payload instanceof DeviceEventOccurred) {
      this.device.handleEventOccurred(payload.event);
    } else {
      console.log("invalid payload: " + typeof payload);
    }
  }

  private onDisconnect() {
  }

  private async getShadows(): Promise<PropertyOperation[]> {
    console.log("getShadows");

    const properties: PropertyOperation[] = [];
    for (let s of this.device.services) {
      const service = s[1];
      for (let p of service.properties) {
        const property = p[1];
        if (property.access.isReadable) {
          const o = new PropertyOperation();
          o.pid = PropertyID.create(this.device.did, service.iid, property.iid);
          properties.push(o);
        }
      }
    }

    let x = await this.client
      .sendQuery(new QueryGetProperties(this.client.getNextStanzaId(), properties), 3);
    if (x instanceof ResultGetProperties) {
      return x.properties;
    } else {
      return [];
    }
  }

  private doKeepalive(): void {
    this.checkClient();
    this.client
      .sendQuery(new QueryPing(this.client.getNextStanzaId()), 3)
      .then(x => {
        console.log('recv pong: ', x.id);
      })
      .catch(e => {
        console.log('ping failed: ', e);
      });
  }

  private checkClient(): void {
    if (this.client == null) {
      throw new Error('client not create!');
    }
  }

  uninitialized(): boolean {
    return this.status === ControllerStatus.UNINITIALIZED;
  }
}
