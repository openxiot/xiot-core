import {Component, Input, OnInit} from '@angular/core';
import {Argument, Property, PropertyController, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzCardComponent} from "ng-zorro-antd/card";
import {NzTagComponent} from "ng-zorro-antd/tag";
import {NgIf} from "@angular/common";
import {NzListComponent, NzListItemComponent} from "ng-zorro-antd/list";
import {PropertyValueControllerComponent} from "../property-value/property-value.component";

@Component({
  selector: 'debugger-argument-controller',
  standalone: true,
  imports: [
    NzCardComponent,
    NzTagComponent,
    NgIf,
    NzListComponent,
    NzListItemComponent,
    PropertyValueControllerComponent
  ],
  templateUrl: './argument.component.html'
})
export class ArgumentControllerComponent implements OnInit {
  @Input() service!: ServiceController;
  @Input() argument!: Argument;
  @Input() init: boolean = false;

  values: PropertyController[] = [];

  constructor(public msg: NzMessageService) {
  }

  ngOnInit(): void {
    if (this.init) {
      for (let i = 0; i < this.argument.minRepeat; ++i) {
        this.addOneValue(false);
      }

      for (let i = this.argument.minRepeat; i < this.argument.maxRepeat; ++i) {
        this.addOneValue(true);
      }
    }
  }

  addValue() {
    this.addOneValue(true);
  }

  removeValue(value: PropertyController) {
    const index = this.getIndex(value);
    if (index > -1) {
      this.argument.values.splice(index, 1);
    }
  }

  private addOneValue(optional: boolean) {
    const property = this.service.properties.get(this.argument.piid);
    if (property) {
      const index = this.getMaxIndex() + 1;
      const newValue: PropertyController = new PropertyController(property);
      newValue.iid = this.argument.piid;
      newValue.type._index = index;
      newValue.type._optional = optional;
      this.values.push(newValue);
    }
  }

  private getMaxIndex(): number {
    let index = 0;

    for (const p of this.argument.values) {
      if (index < p.type._index) {
        index = p.type._index;
      }
    }

    return index;
  }

  private getIndex(value: Property): number {
    for (let i = 0; i < this.values.length; ++i) {
      const v = this.values[i];
      if (value.type._index == v.type._index) {
        return i;
      }
    }

    return -1;
  }

  // refresh() {
  //   console.log('refresh: ', this.argument.piid);
  //   for (let i = 0; i < this.argument.properties.length; ++i) {
  //     const v = this.argument.properties[i];
  //     console.log('value: ', v.value.currentValue.getObjectValue());
  //   }
  //
  //   this.changeRef.markForCheck();
  //   this.changeRef.detectChanges();
  // }
}
