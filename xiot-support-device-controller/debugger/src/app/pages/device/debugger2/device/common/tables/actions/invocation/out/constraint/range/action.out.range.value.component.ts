import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSliderModule} from 'ng-zorro-antd/slider';
import {NgForOf, NgIf} from '@angular/common';
import {NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'action-out-range-value',
  templateUrl: './action.out.range.value.component.html',
  styleUrls: ['./action.out.range.value.component.less'],
  imports: [
    ReactiveFormsModule,
    FormsModule,
    NzSliderModule,
    NgForOf,
    NgIf,
    NzSpaceModule
  ],
  standalone: true,
  providers: []
})
export class ActionOutRangeValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
