import { Component, Input } from '@angular/core';
import { ServiceController, EventController } from '@gkct/xiot-core-spec-ts';
import { NzMessageService } from 'ng-zorro-antd/message';
import {NzColDirective, NzRowDirective} from "ng-zorro-antd/grid";
import {NzCardComponent} from "ng-zorro-antd/card";
import {NgForOf, NgIf} from "@angular/common";
import {ArgumentControllerComponent} from "../argument/argument.component";

@Component({
  selector: 'debugger-event-controller',
  standalone: true,
  imports: [
    NzRowDirective,
    NzColDirective,
    NzCardComponent,
    NgForOf,
    NgIf,
    ArgumentControllerComponent
  ],
  templateUrl: './event.component.html'
})
export class EventControllerComponent {
  @Input() service!: ServiceController;
  @Input() event!: EventController;

  constructor(public msg: NzMessageService) {}
}
