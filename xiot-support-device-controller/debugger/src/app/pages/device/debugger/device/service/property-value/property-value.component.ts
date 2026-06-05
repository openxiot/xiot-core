import { Component, Input } from '@angular/core';
import { DataValueFactory, PropertyController, DataFormat } from '@gkct/xiot-core-spec-ts';
import { NzMessageService } from 'ng-zorro-antd/message';
import {NzOptionComponent, NzSelectComponent} from "ng-zorro-antd/select";
import {NgForOf, NgIf, NgStyle, NgSwitch, NgSwitchCase} from "@angular/common";
import {FormsModule} from "@angular/forms";
import {NzColDirective, NzRowDirective} from "ng-zorro-antd/grid";
import {NzSliderComponent} from "ng-zorro-antd/slider";
import {NzInputNumberComponent} from "ng-zorro-antd/input-number";
import {NzSwitchComponent} from "ng-zorro-antd/switch";
import {NzInputDirective} from "ng-zorro-antd/input";

@Component({
  selector: 'debugger-property-controller-value',
  standalone: true,
  imports: [
    NzSelectComponent,
    NgIf,
    FormsModule,
    NgForOf,
    NzOptionComponent,
    NzRowDirective,
    NzColDirective,
    NzSliderComponent,
    NzInputNumberComponent,
    NgStyle,
    NzSwitchComponent,
    NgSwitch,
    NgSwitchCase,
    NzInputDirective
  ],
  templateUrl: './property-value.component.html'
})
export class PropertyValueControllerComponent {
  @Input() showTitle: boolean = false;
  @Input() property!: PropertyController;

  // stringValue = '';
  // numberValue = 0;
  // booleanValue = false;

  constructor(public msg: NzMessageService) {
    console.log("PropertyValueControllerComponent.constructor");

    // if (this.property) {
    //   console.log("addObserver for " + this.property.iid);
    //   this.property.addObserver(value => this.update(value));
    // }
  }

  updateStringValue(value: string) {
    const v = DataValueFactory.createFromString(this.property.format, value);

    if (this.property.setValue(v.rawValue())) {
      console.log('updateStringValue ok');
    } else {
      console.log('updateStringValue failed');
    }
  }

  updateValue(value: any) {
    console.log('updateValue: typeof value => ', typeof value);
    console.log('format => ', this.property.format.toString());
    console.log('value => ', value);

    if (this.property.setValue(value)) {
      console.log('updateValue ok');
    } else {
      console.log('updateValue failed');
    }
  }

  // private update(value: any): void {
  //   console.log('update: ' + value);
  //
  //   switch (this.property.format) {
  //     case DataFormat.BOOL:
  //       this.booleanValue = value;
  //       break;
  //
  //     case DataFormat.FLOAT:
  //     case DataFormat.UINT8:
  //     case DataFormat.UINT16:
  //     case DataFormat.UINT32:
  //     case DataFormat.INT8:
  //     case DataFormat.INT16:
  //     case DataFormat.INT32:
  //     case DataFormat.INT64:
  //       this.numberValue = value;
  //       this.stringValue = value.toString();
  //       break;
  //
  //     case DataFormat.STRING:
  //       this.stringValue = value;
  //       break;
  //
  //     case DataFormat.TLV8:
  //       this.stringValue = value;
  //       break;
  //
  //     case DataFormat.HEX:
  //       this.stringValue = value;
  //       break;
  //
  //     default:
  //       break;
  //   }
  // }
}
