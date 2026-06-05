import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NzInputNumberModule} from 'ng-zorro-antd/input-number';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NzSpaceModule} from 'ng-zorro-antd/space';
import {NgForOf, NgIf} from '@angular/common';

@Component({
  selector: 'property-read-uint16-value',
  templateUrl: './property.read.uint16.value.component.html',
  styleUrls: ['./property.read.uint16.value.component.less'],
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
export class PropertyReadUint16ValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
