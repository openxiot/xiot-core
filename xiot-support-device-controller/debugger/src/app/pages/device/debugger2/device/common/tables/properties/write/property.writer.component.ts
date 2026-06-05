import {Component, inject} from '@angular/core';
import {NzButtonModule} from 'ng-zorro-antd/button';
import {NZ_MODAL_DATA, NzModalRef} from 'ng-zorro-antd/modal';
import {NzFormModule} from 'ng-zorro-antd/form';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {Property, PropertyOperation} from '@gkct/xiot-core-spec-ts';
import {NzDividerModule} from 'ng-zorro-antd/divider';
import {NzBadgeModule} from 'ng-zorro-antd/badge';
import {NzDescriptionsModule} from 'ng-zorro-antd/descriptions';
import {NzResultModule} from 'ng-zorro-antd/result';
import {NzGridModule} from 'ng-zorro-antd/grid';
import {NzIconModule} from 'ng-zorro-antd/icon';
import {NzTableModule} from 'ng-zorro-antd/table';
import {IPropertyData} from '../IPropertyData';
import {NgForOf, NgIf, NgStyle, NgSwitch, NgSwitchCase, NgSwitchDefault} from '@angular/common';
import {NzInputDirective} from 'ng-zorro-antd/input';
import {NzInputNumberComponent} from 'ng-zorro-antd/input-number';
import {NzOptionComponent, NzSelectComponent} from 'ng-zorro-antd/select';
import {NzSliderComponent} from 'ng-zorro-antd/slider';
import {NzSwitchComponent} from 'ng-zorro-antd/switch';
import {NzTagComponent} from 'ng-zorro-antd/tag';
import {firstValueFrom, map} from 'rxjs';

@Component({
  selector: 'property-writer',
  templateUrl: './property.writer.component.html',
  styleUrls: ['./property.writer.component.less'],
  imports: [
    ReactiveFormsModule,
    NzButtonModule,
    NzFormModule,
    NzDividerModule,
    NzBadgeModule,
    NzDescriptionsModule,
    NzResultModule,
    NzGridModule,
    NzIconModule,
    NzTableModule,
    NgForOf,
    NgIf,
    NgSwitchCase,
    NzInputDirective,
    NzInputNumberComponent,
    NzOptionComponent,
    NzSelectComponent,
    NzSliderComponent,
    NzSwitchComponent,
    NzTagComponent,
    FormsModule,
    NgStyle,
    NgSwitch,
    NgSwitchDefault
  ],
  providers: [],
  standalone: true
})
export class PropertyWriterComponent {

  readonly #modal = inject(NzModalRef);
  readonly data: IPropertyData = inject(NZ_MODAL_DATA);
  operation: PropertyOperation | null = null;
  value: any;

  constructor(
  ) {
    console.log('did: ', this.data.did);
    console.log('service: ', this.data.service.iid);
    console.log('property: ', this.data.property.iid);
  }

  destroyModal(): void {
    this.#modal.destroy({data: 'this the result data'});
  }

  async doWrite(): Promise<PropertyOperation> {
    console.log('doWrite');

    this.operation = null;

    const property: PropertyOperation = new PropertyOperation();
    property.pid.did = this.data.did;
    property.pid.siid = this.data.service.iid;
    property.pid.iid = this.data.property.iid;
    property.value = this.value;

    // TODO: 待实现
    // return firstValueFrom(
    //   this.device.setProperty(property)
    //     .pipe(map(x => this.operation = x))
    // );

    return new Promise(resolve => setTimeout(resolve, 1000));
  }

  updateStringValue(value: string) {
    if (this.data.property.trySetValue(value)) {
      console.log('updateStringValue ok');
      this.value = value;

      // 删除operation，隐藏调用结果
      this.operation = null;
    } else {
      console.log('updateStringValue failed');
    }
  }

  updateValue(value: any) {
    if (this.data.property.setValue(value)) {
      console.log('updateValue ok');

      this.value = value;

      // 删除operation，隐藏调用结果
      this.operation = null;
    } else {
      console.log('updateValue failed');
    }
  }

  getProperty(iid: number): Property | undefined {
    return this.data.service.properties.get(iid);
  }
}
