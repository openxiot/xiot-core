import {Component, Input} from '@angular/core';
import {PropertyController, ServiceController, Property} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NgForOf, NgIf} from "@angular/common";
import {FormsModule} from "@angular/forms";
import {NzTagComponent} from 'ng-zorro-antd/tag';

@Component({
  selector: 'debugger-property-value',
  standalone: true,
  imports: [
    NgIf,
    FormsModule,
    NgForOf,
    NzTagComponent,
  ],
  templateUrl: './property-value.component.html'
})
export class PropertyValueComponent {
  @Input() service!: ServiceController;
  @Input() property!: PropertyController;

  constructor(public msg: NzMessageService) {
    console.log("PropertyValueComponent.constructor");
  }

  getProperty(iid: number): Property | undefined {
    return this.service?.properties.get(iid);
  }
}
