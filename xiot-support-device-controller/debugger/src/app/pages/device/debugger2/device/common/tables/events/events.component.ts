import {Component, Input} from '@angular/core';
import {Property, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzTableComponent, NzTableModule} from "ng-zorro-antd/table";
import {NgForOf, NgIf} from "@angular/common";
import {NzTagModule} from 'ng-zorro-antd/tag';
import {NzTooltipDirective} from 'ng-zorro-antd/tooltip';
import {NzIconModule} from 'ng-zorro-antd/icon';
import {NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'debugger-events-controller',
  standalone: true,
  imports: [
    NgForOf,
    NgIf,
    NzTableModule,
    NzTableComponent,
    NzTagModule,
    NzTooltipDirective,
    NzIconModule,
    NzSpaceModule,
  ],
  templateUrl: './events.component.html'
})
export class EventsControllerComponent {

  @Input() did!: string;

  @Input() service!: ServiceController;

  constructor(public msg: NzMessageService) {
    console.log("EventsControllerComponent.constructor");
  }

  protected getProperty(iid: number): Property | undefined {
    return this.service.properties.get(iid);
  }
}
