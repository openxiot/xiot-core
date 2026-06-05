import {Component, Input, ViewContainerRef} from '@angular/core';
import {PropertyController, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzTableComponent, NzTableModule} from "ng-zorro-antd/table";
import {NgIf} from "@angular/common";
import {NzTagModule} from 'ng-zorro-antd/tag';
import {NzIconModule} from 'ng-zorro-antd/icon';
import {NzSpaceModule} from 'ng-zorro-antd/space';
import {PropertyValueComponent} from './property-value/property-value.component';
import {PropertyWriterComponent} from './write/property.writer.component';
import {IPropertyData} from './IPropertyData';
import {NzModalService} from 'ng-zorro-antd/modal';
import {PropertyReaderComponent} from './read/property.reader.component';
import {NzDividerComponent} from 'ng-zorro-antd/divider';

@Component({
  selector: 'debugger-properties-controller',
  standalone: true,
  imports: [
    NgIf,
    NzIconModule,
    NzSpaceModule,
    NzTableModule,
    NzTableComponent,
    NzTagModule,
    PropertyValueComponent,
    NzDividerComponent,
  ],
  templateUrl: './properties.component.html',
  providers: [
    NzModalService
  ]
})
export class PropertiesControllerComponent {

  @Input() did!: string;

  @Input() service!: ServiceController;

  constructor(
    private modal: NzModalService,
    private viewContainerRef: ViewContainerRef,
    private msg: NzMessageService
  ) {
    console.log("PropertiesControllerComponent.constructor");
  }

  // setProperty(p: PropertyController) {
  // p.set(p.value.value().rawValue())
  //   .then(value => {
  //     console.log("setProperty ok");
  //     p._result.available = true;
  //     p._result.status = 0;
  //     p._result.description = '成功';
  //     setInterval(() => { p._result.available = false; }, 1000 * 10);
  //   })
  //   .catch(error => {
  //     console.log("setProperty failed: ", error);
  //     p._result.available = true;
  //     p._result.status = 0;
  //     p._result.description = error.toString();
  //     setInterval(() => { p._result.available = false; }, 1000 * 60);
  //   });
  // }

  setProperty(property: PropertyController) {
    // 创建完就显示，不需要拿返回值。
    this.modal.create<PropertyWriterComponent, IPropertyData>({
      nzTitle: property.description.get('zh-CN'),
      nzContent: PropertyWriterComponent,
      nzViewContainerRef: this.viewContainerRef,
      nzData: {
        did: this.did,
        service: this.service,
        property: property
      },
      nzFooter: [
        {
          label: '取消',
          onClick: component => component!.destroyModal()
        },
        {
          label: '写属性',
          danger: true,
          type: 'primary',
          onClick: component => component!.doWrite()
        }
      ],
      nzDraggable: false,
      nzWidth: 600
    });

    // modal.afterOpen.subscribe(() => console.log('[afterOpen] emitted!'));
    // // Return a result when closed
    // modal.afterClose.subscribe(result => console.log('[afterClose] The result is:', result));
    // const instance = modal.getContentComponent();
    // delay until modal instance created
    // setTimeout(() => {
    //   instance.subtitle = 'sub title is changed';
    // }, 2000);
  }

  getProperty(property: PropertyController) {
    this.modal.create<PropertyReaderComponent, IPropertyData>({
      nzTitle: property.description.get('zh-CN'),
      nzContent: PropertyReaderComponent,
      nzViewContainerRef: this.viewContainerRef,
      nzData: {
        did: this.did,
        service: this.service,
        property: property
      },
      nzFooter: [
        {
          label: '取消',
          onClick: component => component!.destroyModal()
        },
        {
          label: '读属性',
          danger: true,
          type: 'primary',
          onClick: component => component!.doRead()
        }
      ],
      nzDraggable: false,
      nzWidth: 600
    });
  }
}
