import {Component, Input} from '@angular/core';
import {DeviceController, ServiceController} from "@gkct/xiot-core-spec-ts";
import {NgIf} from "@angular/common";
import {NzMenuModule} from 'ng-zorro-antd/menu';
import {NzLayoutModule} from 'ng-zorro-antd/layout';
import {NzListModule} from 'ng-zorro-antd/list';
import {NzTagComponent} from 'ng-zorro-antd/tag';
import {ActionsControllerComponent} from '../common/tables/actions/actions.component';
import {EventsControllerComponent} from '../common/tables/events/events.component';
import {PropertiesControllerComponent} from '../common/tables/properties/properties.component';
import {NzCardModule} from 'ng-zorro-antd/card';
import {NzTabsModule} from 'ng-zorro-antd/tabs';

@Component({
  selector: 'debugger-tabs',
  templateUrl: './debugger.tabs.component.html',
  styleUrls: ['./debugger.tabs.component.less'],
  standalone: true,
  imports: [
    NgIf,
    NzMenuModule,
    NzLayoutModule,
    NzListModule,
    NzTagComponent,
    NzCardModule,
    NzTabsModule,
    ActionsControllerComponent,
    EventsControllerComponent,
    PropertiesControllerComponent,
  ],
  providers: [
  ],
})
export class DebuggerTabsComponent {

  @Input()
  device: DeviceController | undefined = undefined;

  @Input()
  style: number = 0;

  service!: ServiceController;
}
