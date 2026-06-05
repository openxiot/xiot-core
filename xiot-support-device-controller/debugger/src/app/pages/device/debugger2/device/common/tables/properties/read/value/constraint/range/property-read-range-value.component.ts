import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSliderModule} from 'ng-zorro-antd/slider';
import {NgForOf, NgIf} from '@angular/common';
import {NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'property-read-range-value',
  templateUrl: 'property-read-range-value.component.html',
  styleUrls: ['property-read-range-value.component.less'],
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
export class PropertyReadRangeValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
