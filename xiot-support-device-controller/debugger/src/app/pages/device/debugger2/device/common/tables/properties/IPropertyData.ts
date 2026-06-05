import {PropertyController, ServiceController} from '@gkct/xiot-core-spec-ts';

export interface IPropertyData {
  did: string;
  service: ServiceController;
  property: PropertyController;
}
