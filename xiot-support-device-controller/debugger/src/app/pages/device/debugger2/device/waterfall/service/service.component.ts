import {Component, Input} from '@angular/core';
import {ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzCardComponent} from "ng-zorro-antd/card";
import {NzTagComponent} from "ng-zorro-antd/tag";
import {PropertiesControllerComponent} from "../../common/tables/properties/properties.component";
import {NgIf} from "@angular/common";
import {ActionsControllerComponent} from '../../common/tables/actions/actions.component';
import {EventsControllerComponent} from '../../common/tables/events/events.component';
import {NzIconDirective} from 'ng-zorro-antd/icon';
import {NzDividerComponent} from 'ng-zorro-antd/divider';

@Component({
  selector: 'debugger-service-controller',
  standalone: true,
  imports: [
    NzCardComponent,
    NzTagComponent,
    PropertiesControllerComponent,
    NgIf,
    ActionsControllerComponent,
    EventsControllerComponent,
    NzIconDirective,
    NzDividerComponent
  ],
  templateUrl: './service.component.html'
})
export class ServiceControllerComponent {

  @Input() did!: string;

  @Input() service!: ServiceController;

  expand: boolean = false;

  constructor(public msg: NzMessageService) {
  }

  onExpandChanged() {
    this.expand = !this.expand;
  }
}
