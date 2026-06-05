import {Component, Input} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NzInputNumberModule} from 'ng-zorro-antd/input-number';
import {Property} from '@gkct/xiot-core-spec-ts';
import {NgForOf, NgIf} from '@angular/common';
import {NzSpaceModule} from 'ng-zorro-antd/space';

@Component({
  selector: 'property-read-uint32-value',
  templateUrl: './property.read.uint32.value.component.html',
  styleUrls: ['./property.read.uint32.value.component.less'],
  imports: [
    ReactiveFormsModule,
    NzInputNumberModule,
    FormsModule,
    NgForOf,
    NgIf,
    NzSpaceModule,
  ],
  standalone: true,
  providers: []
})
export class PropertyReadUint32ValueComponent {

  @Input() property: Property | undefined;

  @Input() value!: any;
}
