import {Component, Input} from '@angular/core';
import {ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NgIf} from "@angular/common";
import {PropertiesControllerComponent} from '../../common/tables/properties/properties.component';
import {ActionsControllerComponent} from '../../common/tables/actions/actions.component';
import {EventsControllerComponent} from '../../common/tables/events/events.component';
import {NzTabsModule} from 'ng-zorro-antd/tabs';

@Component({
  selector: 'debugger-tabs-service',
  templateUrl: './tabs.service.component.html',
  styleUrls: ['./tabs.service.component.less'],
  standalone: true,
  imports: [
    NgIf,
    NzTabsModule,
    PropertiesControllerComponent,
    ActionsControllerComponent,
    EventsControllerComponent
  ],
})
export class TabsServiceComponent {

  @Input() did!: string;

  @Input() service!: ServiceController;

  constructor(public msg: NzMessageService) {
  }
}
