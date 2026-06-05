import {ActionController, ServiceController} from '@gkct/xiot-core-spec-ts';

export interface IActionData {
  did: string;
  service: ServiceController;
  action: ActionController;
}
