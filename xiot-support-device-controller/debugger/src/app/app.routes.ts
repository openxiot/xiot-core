import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: '/device'
  },
  {
    path: 'device',
    data: { breadcrumb: '设备' },
    loadChildren: () => import('./pages/device/device.routes').then(m => m.DEVICE_ROUTES)
  }
];
