import {Component, Input} from '@angular/core';
import {PropertyController, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzTableComponent, NzTableModule} from "ng-zorro-antd/table";
import {NgForOf, NgIf, NgSwitch, NgSwitchCase, NgSwitchDefault} from "@angular/common";
import {NzTagComponent} from "ng-zorro-antd/tag";
import {NzPopoverDirective} from "ng-zorro-antd/popover";
import {PropertyValueControllerComponent} from "../property-value/property-value.component";
import {NzButtonComponent} from "ng-zorro-antd/button";

@Component({
  selector: 'debugger-properties-controller',
  standalone: true,
  imports: [
    NzTableModule,
    NzTableComponent,
    NgForOf,
    NzTagComponent,
    NgSwitch,
    NzPopoverDirective,
    NgSwitchCase,
    NgSwitchDefault,
    NgIf,
    PropertyValueControllerComponent,
    NzButtonComponent
  ],
  templateUrl: './properties.component.html'
})
export class PropertiesControllerComponent {
  @Input() service!: ServiceController;

  constructor(public msg: NzMessageService) {
    console.log("PropertiesControllerComponent.constructor");
  }

  setProperty(p: PropertyController) {
    p.set(p.value.value().rawValue())
      .then(value => {
        console.log("setProperty ok");
        p._result.available = true;
        p._result.status = 0;
        p._result.description = '成功';
        setInterval(() => { p._result.available = false; }, 1000 * 10);
      })
      .catch(error => {
        console.log("setProperty failed: ", error);
        p._result.available = true;
        p._result.status = 0;
        p._result.description = error.toString();
        setInterval(() => { p._result.available = false; }, 1000 * 60);
      });
  }
}
