import {Component, Input} from '@angular/core';
import {DeviceController, ServiceController} from "@gkct/xiot-core-spec-ts";
import {NgIf, NgSwitch, NgSwitchCase} from "@angular/common";
import {NzMenuModule} from 'ng-zorro-antd/menu';
import {NzLayoutModule} from 'ng-zorro-antd/layout';
import {NzListModule} from 'ng-zorro-antd/list';
import {NzTagComponent} from 'ng-zorro-antd/tag';
import {TabsServiceComponent} from './tabs/tabs.service.component';
import {WaterfallServiceComponent} from './waterfall/waterfall.service.component';

@Component({
  selector: 'debugger-slider',
  templateUrl: './debugger.slider.component.html',
  styleUrls: ['./debugger.slider.component.less'],
  standalone: true,
  imports: [
    NgIf,
    NzMenuModule,
    NzLayoutModule,
    NzListModule,
    NzTagComponent,
    TabsServiceComponent,
    WaterfallServiceComponent,
    NgSwitch,
    NgSwitchCase,
  ],
  providers: [
  ],
})
export class DebuggerSliderComponent {

  @Input()
  device: DeviceController | undefined = undefined;

  @Input()
  style: number = 0;

  service!: ServiceController;

  onClickService(s: ServiceController) {
    this.service = s;
  }
}
