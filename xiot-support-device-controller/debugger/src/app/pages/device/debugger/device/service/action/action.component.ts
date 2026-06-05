import {Component, Input} from '@angular/core';
import {ActionController, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzColDirective, NzRowDirective} from "ng-zorro-antd/grid";
import {NzCardComponent} from "ng-zorro-antd/card";
import {NgForOf, NgIf} from "@angular/common";
import {ArgumentControllerComponent} from "../argument/argument.component";

@Component({
  selector: 'debugger-action-controller',
  standalone: true,
  imports: [
    NzRowDirective,
    NzColDirective,
    NzCardComponent,
    NgForOf,
    ArgumentControllerComponent,
    NgIf
  ],
  templateUrl: './action.component.html'
})
export class ActionControllerComponent {
  @Input() service!: ServiceController;
  @Input() action!: ActionController;

  constructor(public msg: NzMessageService) {
  }
}
