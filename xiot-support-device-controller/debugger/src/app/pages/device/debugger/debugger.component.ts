import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subscription} from "rxjs";
import {Device, DeviceCodec, DeviceControllerCodec} from "@gkct/xiot-core-spec-ts";
import {NzMessageService} from "ng-zorro-antd/message";
import {ControllerService} from "./service/controller.service";
import { HttpClient } from "@angular/common/http";
import {NzI18nService} from "ng-zorro-antd/i18n";
import {NzListComponent, NzListItemComponent} from "ng-zorro-antd/list";
import {ServiceControllerComponent} from "./device/service/service.component";
import {ActivatedRoute} from "@angular/router";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-debugger',
  templateUrl: './debugger.component.html',
  styleUrls: ['./debugger.component.css'],
  standalone: true,
  imports: [
    NzListComponent,
    NzListItemComponent,
    ServiceControllerComponent,
    NgIf
  ],
  providers: [
    ControllerService
  ],
})
export class DebuggerComponent implements OnInit, OnDestroy{

  private route$!: Subscription;
  loading = false;
  device!: Device;

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    public i18n: NzI18nService,
    public msg: NzMessageService,
    public controller: ControllerService
  ) {
    console.log('constructor');
  }

  ngOnInit(): void {
    console.log('ngOnInit');
    this.route$ = this.route.params.subscribe(res => {
      let did = res['did'] || 'null';
      console.log("did: ", did)
      this.loadDevice(did);
    });
  }

  ngOnDestroy(): void {
    console.log('ngOnDestroy');
    this.controller.disconnect();
  }

  private loadDevice(did: string) {
    this.loading = true;
    const params = { did: did };
    this.http.get('/v1/device', { params }).subscribe((res: any) => {
      console.log('loadDevice: ', res);
      this.device = DeviceCodec.decode(res);
      this.loadInstance(this.device.summary!.type.toString());
    });
  }

  private loadInstance(type: string): void {
    console.log('loadInstance: ', type);
    const params = { type: type };
    this.http.get('/v1/instance', { params }).subscribe((res: any) => {
      console.log('loadInstance: ', res);
      const device = DeviceControllerCodec.decode(res);
      device.did = this.device.did;
      this.controller.initialize(device);
      this.connect();
    });
  }

  private connect() {
    const host = window.location.hostname;
    const port = 9090;
    const uri = '/controller';

    console.info(`connect to ${host}:${port}/${uri}`);

    this.controller
      .connect(host, port, uri)
      .then(() => {
        console.log('connect ok');
        this.loading = false;
      })
      .catch(e => {
        console.log('connect failed!');
        this.msg.error(`连接设备失败: ${e}`);
      });
  }
}
