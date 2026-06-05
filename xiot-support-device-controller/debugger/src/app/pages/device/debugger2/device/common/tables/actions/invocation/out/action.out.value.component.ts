import {Component, Input} from '@angular/core';
import {ReactiveFormsModule} from '@angular/forms';
import {
  Argument,
  Property,
  ServiceController
} from '@gkct/xiot-core-spec-ts';
import {NgIf, NgSwitch, NgSwitchCase} from '@angular/common';
import {ActionOutListValueComponent} from './constraint/list/action.out.list.value.component';
import {ActionOutRangeValueComponent} from './constraint/range/action.out.range.value.component';
import {ActionOutInt8ValueComponent} from './free/number/int8/action.out.int8.value.component';
import {ActionOutInt16ValueComponent} from './free/number/int16/action.out.int16.value.component';
import {ActionOutInt32ValueComponent} from './free/number/int32/action.out.int32.value.component';
import {ActionOutUint8ValueComponent} from './free/number/uint8/action.out.uint8.value.component';
import {ActionOutUint16ValueComponent} from './free/number/uint16/action.out.uint16.value.component';
import {ActionOutFloatValueComponent} from './free/number/float/action.out.float.value.component';
import {ActionOutUint32ValueComponent} from './free/number/uint32/action.out.uint32.value.component';
import {ActionOutStringValueComponent} from './free/string/action.out.string.value.component';
import {ActionOutCombinationValueComponent} from './free/combination/action.out.combination.value.component';
import {ActionOutBooleanValueComponent} from './free/boolean/action.out.boolean.value.component';

@Component({
  selector: 'action-out-value',
  templateUrl: './action.out.value.component.html',
  styleUrls: ['./action.out.value.component.less'],
  imports: [
    ReactiveFormsModule,
    NgIf,
    NgSwitch,
    NgSwitchCase,
    ActionOutListValueComponent,
    ActionOutRangeValueComponent,
    ActionOutInt8ValueComponent,
    ActionOutInt16ValueComponent,
    ActionOutInt32ValueComponent,
    ActionOutUint8ValueComponent,
    ActionOutUint16ValueComponent,
    ActionOutFloatValueComponent,
    ActionOutUint32ValueComponent,
    ActionOutStringValueComponent,
    ActionOutCombinationValueComponent,
    ActionOutBooleanValueComponent,
  ],
  standalone: true,
  providers: []
})
export class ActionOutValueComponent {

  @Input() service: ServiceController | undefined;

  @Input() argument: Argument | undefined;

  @Input() values: any | undefined;

  constructor(
  ) {
  }

  get property(): Property | undefined {
    return this.service?.properties.get(this.argument?.piid || 0) || undefined;
  }
}
