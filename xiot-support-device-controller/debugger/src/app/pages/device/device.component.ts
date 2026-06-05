import { Component, OnInit } from '@angular/core';
import {NzCardComponent, NzCardGridDirective} from "ng-zorro-antd/card";
import {NgForOf, NgIf, NgStyle, NgSwitch, NgSwitchCase} from "@angular/common";
import {NzIconDirective} from "ng-zorro-antd/icon";
import {RouterLink} from "@angular/router";
import {NzSpinComponent} from "ng-zorro-antd/spin";
import { HttpClient } from "@angular/common/http";
import {Device, DeviceCodec} from "@gkct/xiot-core-spec-ts";
import {NzMessageService} from "ng-zorro-antd/message";
import {NzThAddOnComponent} from "ng-zorro-antd/table";
import {NzTagComponent} from "ng-zorro-antd/tag";
import {NzColDirective, NzRowDirective} from "ng-zorro-antd/grid";

@Component({
  selector: 'app-device',
  standalone: true,
  templateUrl: './device.component.html',
  imports: [
    NzCardComponent,
    NzCardGridDirective,
    NgStyle,
    NzIconDirective,
    RouterLink,
    NgIf,
    NzSpinComponent,
    NzThAddOnComponent,
    NgSwitch,
    NzTagComponent,
    NgForOf,
    NgSwitchCase,
    NzRowDirective,
    NzColDirective
  ],
  styleUrls: ['./device.component.css']
})
export class DeviceComponent implements OnInit {
  loading = true;
  devices: Device[] = [];

  constructor(
    private http: HttpClient,
    public msg: NzMessageService,
  ) {
  }

  ngOnInit() {
    console.log('ngOnInit');
    this.loadDevices();
  }

  private loadDevices() {
    this.loading = true;

    this.http.get('/v1/devices').subscribe((res: any) => {
      console.log('loadDevice: ', res);
      this.devices = DeviceCodec.decodeArray(res);
      this.loading = false;
    });
  }
}
