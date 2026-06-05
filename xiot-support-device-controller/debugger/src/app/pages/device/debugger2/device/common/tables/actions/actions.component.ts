import {Component, Input, ViewContainerRef} from '@angular/core';
import {ActionController, Property, ServiceController} from '@gkct/xiot-core-spec-ts';
import {NzMessageService} from 'ng-zorro-antd/message';
import {NzTableComponent, NzTableModule} from "ng-zorro-antd/table";
import {NgForOf, NgIf } from "@angular/common";
import {NzTagModule} from 'ng-zorro-antd/tag';
import {NzToolTipModule} from 'ng-zorro-antd/tooltip';
import {NzIconModule} from 'ng-zorro-antd/icon';
import {NzSpaceModule} from 'ng-zorro-antd/space';
import {NzModalService} from 'ng-zorro-antd/modal';
import {IActionData} from './IActionData';
import {NzSafeAny} from 'ng-zorro-antd/core/types';
import {ActionInvocationComponent} from './invocation/action.invocation.component';

@Component({
  selector: 'debugger-actions-controller',
  standalone: true,
  imports: [
    NgForOf,
    NgIf,
    NzTableModule,
    NzTableComponent,
    NzTagModule,
    NzToolTipModule,
    NzIconModule,
    NzSpaceModule,
  ],
  templateUrl: './actions.component.html',
  providers: [
    NzModalService
  ]
})
export class ActionsControllerComponent {

  @Input() did!: string;

  @Input() service!: ServiceController;

  constructor(
    private modal: NzModalService,
    private viewContainerRef: ViewContainerRef,
    private msg: NzMessageService
  ) {
    console.log("ActionsControllerComponent.constructor");
  }

  protected getProperty(iid: number): Property | undefined {
    return this.service.properties.get(iid);
  }

  doInvocation(action: ActionController) {
    // 创建完就显示，不需要拿返回值。
    this.modal.create<ActionInvocationComponent, IActionData>({
      nzTitle: action.description.get('zh-CN'),
      nzContent: ActionInvocationComponent,
      nzViewContainerRef: this.viewContainerRef,
      nzData: {
        did: this.did,
        service: this.service,
        action: action
      },
      // nzOnOk: () => {
      //   return new Promise(resolve => setTimeout(resolve, 1000));
      // },
      nzFooter: [
        {
          label: '取消',
          onClick: component => component!.destroyModal()
        },
        {
          label: '调用',
          danger: true,
          type: 'primary',
          disabled: component => (action.in.size > 0 && component!.invalid),
          onClick: component => component!.doInvoke()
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
}
