import {Component, Input} from '@angular/core';
import {NgIf} from "@angular/common";
import {NzMenuModule} from 'ng-zorro-antd/menu';
import {NzLayoutModule} from 'ng-zorro-antd/layout';
import {ServiceControllerComponent} from './service/service.component';
import {NzListModule} from 'ng-zorro-antd/list';
import {DeviceController} from "@gkct/xiot-core-spec-ts";

@Component({
  selector: 'debugger-waterfall',
  templateUrl: './debugger.waterfall.component.html',
  styleUrls: ['./debugger.waterfall.component.less'],
  standalone: true,
  imports: [
    NgIf,
    NzMenuModule,
    NzLayoutModule,
    NzListModule,
    ServiceControllerComponent,
  ],
  providers: [
  ],
})
export class DebuggerWaterfallComponent {

  @Input()
  device: DeviceController | undefined = undefined;

  @Input()
  style: number = 0;
}
