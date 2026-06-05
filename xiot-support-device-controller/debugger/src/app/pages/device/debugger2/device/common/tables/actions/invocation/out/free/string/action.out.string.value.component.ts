import {Component, Input} from '@angular/core';
import {NgForOf, NgIf} from '@angular/common';
import {Property} from '@gkct/xiot-core-spec-ts';
import { NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'action-out-string-value',
  templateUrl: './action.out.string.value.component.html',
  styleUrls: ['./action.out.string.value.component.less'],
  imports: [
    NgIf,
    NgForOf,
    NzSpaceModule
  ],
  standalone: true,
  providers: []
})
export class ActionOutStringValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
