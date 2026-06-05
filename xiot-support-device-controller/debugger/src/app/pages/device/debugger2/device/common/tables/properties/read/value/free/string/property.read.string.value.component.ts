import {Component, Input} from '@angular/core';
import {NgForOf, NgIf} from '@angular/common';
import {Property} from '@gkct/xiot-core-spec-ts';
import { NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'property-read-string-value',
  templateUrl: './property.read.string.value.component.html',
  styleUrls: ['./property.read.string.value.component.less'],
  imports: [
    NgIf,
    NgForOf,
    NzSpaceModule
  ],
  standalone: true,
  providers: []
})
export class PropertyReadStringValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
