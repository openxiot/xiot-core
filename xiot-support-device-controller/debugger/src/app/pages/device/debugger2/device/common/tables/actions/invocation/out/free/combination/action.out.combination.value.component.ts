import {Component, forwardRef, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {Argument, Property, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzSwitchModule} from 'ng-zorro-antd/switch';
import {NzDescriptionsModule} from 'ng-zorro-antd/descriptions';
import {NgForOf, NgIf} from '@angular/common';
import {ActionOutValueComponent} from '../../action.out.value.component';

@Component({
  selector: 'action-out-combination-value',
  templateUrl: './action.out.combination.value.component.html',
  styleUrls: ['./action.out.combination.value.component.less'],
  imports: [
    NzSwitchModule,
    ReactiveFormsModule,
    FormsModule,
    NzDescriptionsModule,
    NgForOf,
    NgIf,
    forwardRef(() => ActionOutValueComponent),
  ],
  standalone: true,
  providers: []
})
export class ActionOutCombinationValueComponent {

  @Input() property: Property | undefined;

  @Input() argument: Argument | undefined;

  @Input() service: ServiceController | undefined;

  @Input() value!: any;

  getMemberName(iid: number): string {
    return this.service?.properties.get(iid)?.description.get('zh-CN') || '';
  }

  getMemberArgument(iid: number): Argument {
    return Argument.of(iid, 1, 1);
  }

  getMemberValue(iid: number): any {
    return this.value.get(iid);
  }
}
