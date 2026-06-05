import {Component, forwardRef, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {Property, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzSwitchModule} from 'ng-zorro-antd/switch';
import {NzDescriptionsModule} from 'ng-zorro-antd/descriptions';
import {NgForOf, NgIf} from '@angular/common';
import {PropertyReadValueComponent} from '../../property.read.value.component';

@Component({
  selector: 'property-read-combination-value',
  templateUrl: './property.read.combination.value.component.html',
  styleUrls: ['./property.read.combination.value.component.less'],
  imports: [
    NzSwitchModule,
    ReactiveFormsModule,
    FormsModule,
    NzDescriptionsModule,
    NgForOf,
    NgIf,
    forwardRef(() => PropertyReadValueComponent),
  ],
  standalone: true,
  providers: []
})
export class PropertyReadCombinationValueComponent {

  @Input() property: Property | undefined;

  @Input() service: ServiceController | undefined;

  @Input() value!: any;

  getMemberName(iid: number): string {
    return this.service?.properties.get(iid)?.description.get('zh-CN') || '';
  }

  getMemberValue(iid: number): any {
    return this.value.get(iid);
  }
}
