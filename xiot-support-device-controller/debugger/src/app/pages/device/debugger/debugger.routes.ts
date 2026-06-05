import { Routes } from '@angular/router';
import {DebuggerComponent} from "./debugger.component";

export const DEBUGGER_ROUTES: Routes = [
  {
    path: '',
    // path: ':did',
    // data: { breadcrumb: '调试器' },
    component: DebuggerComponent
  },
];
