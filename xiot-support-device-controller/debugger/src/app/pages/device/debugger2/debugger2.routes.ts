import { Routes } from '@angular/router';
import {Debugger2Component} from "./debugger2.component";

export const DEBUGGER_ROUTES: Routes = [
  {
    path: '',
    // path: ':did',
    // data: { breadcrumb: '调试器' },
    component: Debugger2Component
  },
];
