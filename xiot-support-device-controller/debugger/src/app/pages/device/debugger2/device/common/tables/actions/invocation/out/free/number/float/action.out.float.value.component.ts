import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NzInputNumberModule} from 'ng-zorro-antd/input-number';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSpaceModule} from 'ng-zorro-antd/space';
import {NgForOf, NgIf} from '@angular/common';

@Component({
  selector: 'action-out-float-value',
  templateUrl: './action.out.float.value.component.html',
  styleUrls: ['./action.out.float.value.component.less'],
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
export class ActionOutFloatValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
