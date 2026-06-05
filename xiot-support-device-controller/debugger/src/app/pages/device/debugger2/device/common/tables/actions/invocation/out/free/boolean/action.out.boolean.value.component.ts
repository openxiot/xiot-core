import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSwitchModule} from 'ng-zorro-antd/switch';
import {NgForOf, NgIf} from '@angular/common';
import {NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'action-out-boolean-value',
  templateUrl: './action.out.boolean.value.component.html',
  styleUrls: ['./action.out.boolean.value.component.less'],
  imports: [
    NzSwitchModule,
    ReactiveFormsModule,
    FormsModule,
    NgForOf,
    NgIf,
    NzSpaceModule
  ],
  standalone: true,
  providers: []
})
export class ActionOutBooleanValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
