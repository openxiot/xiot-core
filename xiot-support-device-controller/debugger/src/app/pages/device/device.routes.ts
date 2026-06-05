import { Routes } from '@angular/router';
import { DeviceComponent } from './device.component';

export const DEVICE_ROUTES: Routes = [
  {
    path: '',
    component: DeviceComponent
  },
  {
    path: 'debugger/:did',
    data: { breadcrumb: '调试器' },
    loadChildren: () => import('./debugger/debugger.routes').then(m => m.DEBUGGER_ROUTES),
  },
  {
    path: 'debugger2/:did',
    data: { breadcrumb: '调试器' },
    loadChildren: () => import('./debugger2/debugger2.routes').then(m => m.DEBUGGER_ROUTES),
  },
];
