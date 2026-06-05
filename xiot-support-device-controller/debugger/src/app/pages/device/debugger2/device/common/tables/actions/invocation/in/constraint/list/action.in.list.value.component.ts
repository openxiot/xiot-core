import {Component, EventEmitter, Input, Output} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {NzSelectModule} from 'ng-zorro-antd/select';
import {NgForOf} from '@angular/common';
import {Property} from '@gkct/xiot-core-spec-ts';

@Component({
  selector: 'action-in-list-value',
  templateUrl: './action.in.list.value.component.html',
  styleUrls: ['./action.in.list.value.component.less'],
  imports: [
    NzSelectModule,
    ReactiveFormsModule,
    FormsModule,
    NgForOf
  ],
  standalone: true,
  providers: []
})
export class ActionInListValueComponent {

  value: any = '';

  @Input() property: Property | undefined;

  @Output() valueChange = new EventEmitter<any>();

  onValueChanged($event: any) {
    this.valueChange.emit(this.value);
  }
}
