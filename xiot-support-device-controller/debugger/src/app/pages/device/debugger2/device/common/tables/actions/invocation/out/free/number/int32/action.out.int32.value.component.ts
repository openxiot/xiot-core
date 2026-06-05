import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NzInputNumberModule} from 'ng-zorro-antd/input-number';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSpaceModule} from 'ng-zorro-antd/space';
import {NgForOf, NgIf} from '@angular/common';

@Component({
  selector: 'action-out-int32-value',
  templateUrl: './action.out.int32.value.component.html',
  styleUrls: ['./action.out.int32.value.component.less'],
  imports: [
    ReactiveFormsModule,
    NzInputNumberModule,
    FormsModule,
    NzSpaceModule,
    NgForOf,
    NgIf,
  ],
  standalone: true,
  providers: []
})
export class ActionOutInt32ValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
