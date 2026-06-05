import {Component, OnDestroy, OnInit} from '@angular/core';
import {NzMessageService} from "ng-zorro-antd/message";
import {ActivatedRoute} from "@angular/router";
import {NgIf, NgSwitch, NgSwitchCase} from "@angular/common";
import {NzBreadCrumbComponent} from 'ng-zorro-antd/breadcrumb';
import {
    NzPageHeaderBreadcrumbDirective,
    NzPageHeaderContentDirective,
    NzPageHeaderModule,
} from 'ng-zorro-antd/page-header';
import {NzDescriptionsComponent, NzDescriptionsItemComponent} from 'ng-zorro-antd/descriptions';
import {NzMenuModule} from 'ng-zorro-antd/menu';
import {NzLayoutModule} from 'ng-zorro-antd/layout';
import {DebuggerWaterfallComponent} from './device/waterfall/debugger.waterfall.component';
import {DebuggerSliderComponent} from './device/sider/debugger.slider.component';
import {FormsModule} from '@angular/forms';
import {NzSegmentedModule, NzSegmentedOptions} from 'ng-zorro-antd/segmented';
import {DebuggerTabsComponent} from './device/tabs/debugger.tabs.component';
import {ControllerService} from "../debugger/service/controller.service";
import {Device, DeviceCodec, DeviceControllerCodec} from "@gkct/xiot-core-spec-ts";
import {HttpClient} from "@angular/common/http";
import {Urn} from "@gkct/xiot-core-spec-ts/dist/xiot/core/spec/typedef/definition/urn/Urn";

@Component({
    selector: 'main-debugger2',
    templateUrl: './debugger2.component.html',
    styleUrls: ['./debugger2.component.less'],
    standalone: true,
    imports: [
        FormsModule,
        NgIf,
        NzBreadCrumbComponent,
        NzPageHeaderBreadcrumbDirective,
        NzPageHeaderModule,
        NzDescriptionsComponent,
        NzDescriptionsItemComponent,
        NzPageHeaderContentDirective,
        NzMenuModule,
        NzLayoutModule,
        NzSegmentedModule,
        DebuggerWaterfallComponent,
        DebuggerSliderComponent,
        NgSwitch,
        NgSwitchCase,
        DebuggerTabsComponent,
    ],
    providers: [],
})
export class Debugger2Component implements OnInit, OnDestroy {

    // 设备展现风格
    deviceDisplayOptions = ['分栏', '瀑布', '标签页'];
    deviceDisplayStyle: number = 0;

    // 服务展现风格（设备展现风格为'分栏'时有效）
    serviceDisplayOptions = ['标签页', '瀑布'];
    serviceDisplayStyle: number = 0;

    loading = false;
    device!: Device;

    // device: DeviceController<JingdongDeviceAdditional> | undefined = undefined;

    constructor(
        private http: HttpClient,
        private route: ActivatedRoute,
        public controller: ControllerService,
        private msg: NzMessageService,
    ) {
        console.log('constructor');
    }

    ngOnInit(): void {
        console.log('ngOnInit');
        this.loadDevice(this.route.snapshot.params['did']);
    }

    ngOnDestroy(): void {
        console.log('ngOnDestroy');
        this.controller.disconnect();
    }

    private loadDevice(did: string) {
        this.loading = true;
        const params = {did: did};
        this.http.get('/v1/device', {params}).subscribe((res: any) => {
            console.log('loadDevice: ', res);
            this.device = DeviceCodec.decode(res);
            this.loadInstance(this.device.summary!.type.toString());
        });
    }

    private loadInstance(type: string): void {
        console.log('loadInstance: ', type);
        const params = {type: type};
        this.http.get('/v1/instance', {params}).subscribe((res: any) => {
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

    onClickType(type: Urn | undefined) {
        if (type !== undefined) {
            const url = `/v1/instance?type=${type.toString()}`;
            window.open(url, '_blank');
        }
    }
}
