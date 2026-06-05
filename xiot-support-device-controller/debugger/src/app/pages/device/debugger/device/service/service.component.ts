import {Component, Input} from '@angular/core';
import {ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzCardComponent} from "ng-zorro-antd/card";
import {NzTagComponent} from "ng-zorro-antd/tag";
import {PropertiesControllerComponent} from "./properties/properties.component";
import {ActionControllerComponent} from "./action/action.component";
import {EventControllerComponent} from "./event/event.component";
import {NgForOf, NgIf} from "@angular/common";

@Component({
  selector: 'debugger-service-controller',
  standalone: true,
  imports: [
    NzCardComponent,
    NzTagComponent,
    PropertiesControllerComponent,
    ActionControllerComponent,
    EventControllerComponent,
    NgIf,
    NgForOf
  ],
  templateUrl: './service.component.html'
})
export class ServiceControllerComponent {

  @Input() service!: ServiceController;

  constructor(public msg: NzMessageService) {
  }
}
