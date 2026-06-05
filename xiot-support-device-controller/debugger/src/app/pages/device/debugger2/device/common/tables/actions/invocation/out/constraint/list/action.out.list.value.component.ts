import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NgForOf, NgIf} from '@angular/common';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'action-out-list-value',
  templateUrl: './action.out.list.value.component.html',
  styleUrls: ['./action.out.list.value.component.less'],
  imports: [
    ReactiveFormsModule,
    FormsModule,
    NgForOf,
    NgIf,
    NzSpaceModule
  ],
  standalone: true,
  providers: []
})
export class ActionOutListValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;

  getValueDescription(x: any): string | undefined {
    if (this.property) {
      const list = this.property.valueList();
      if (list) {
        const found = list.values.find(v => v.value === x);
        if (found) {
          return found.description.get('zh-CN');
        }
      }
    }

    return undefined;
  }
}
