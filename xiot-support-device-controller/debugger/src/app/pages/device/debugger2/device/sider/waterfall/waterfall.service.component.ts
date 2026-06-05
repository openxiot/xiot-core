import {Component, Input} from '@angular/core';
import {ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NgIf} from "@angular/common";
import {PropertiesControllerComponent} from '../../common/tables/properties/properties.component';
import {ActionsControllerComponent} from '../../common/tables/actions/actions.component';
import {EventsControllerComponent} from '../../common/tables/events/events.component';
import {NzTabsModule} from 'ng-zorro-antd/tabs';

@Component({
  selector: 'debugger-waterfall-service',
  templateUrl: './waterfall.service.component.html',
  styleUrls: ['./waterfall.service.component.less'],
  standalone: true,
  imports: [
    NgIf,
    NzTabsModule,
    PropertiesControllerComponent,
    ActionsControllerComponent,
    EventsControllerComponent
  ],
})
export class WaterfallServiceComponent {

  @Input() did!: string;

  @Input() service!: ServiceController;

  constructor(public msg: NzMessageService) {
  }
}
