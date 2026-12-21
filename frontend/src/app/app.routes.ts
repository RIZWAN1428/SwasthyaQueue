import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Dashboard } from './pages/dashboard/dashboard';
import { Departments } from './pages/departments/departments';
import { Queue } from './pages/queue/queue';
import { RegisterPatient } from './pages/register-patient/register-patient';
import { CreateToken } from './pages/create-token/create-token';
import { Admin } from './pages/admin/admin';
import { MainLayout } from './layout/main-layout/main-layout';
import { authGuard } from './guards/auth-guard';
import { adminGuard } from './guards/admin-guard';
import { PatientDocuments } from './pages/patient-documents/patient-documents';
import { PatientPicker } from './pages/patient-picker/patient-picker';
import { Chat } from './pages/chat/chat';
import { Landing } from './pages/landing/landing';
import { QueueBoard } from './pages/queue-board/queue-board';


export const routes: Routes = [
  { path: 'queue-board', component: QueueBoard },
  { path: '', component: Landing },
  { path: 'login', component: Login },
  {
    path: '',
    component: MainLayout,
    children: [
      { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
      { path: 'departments', component: Departments, canActivate: [authGuard] },
      { path: 'queue/:id', component: Queue },
      { path: 'register-patient', component: RegisterPatient, canActivate: [authGuard] },
      { path: 'create-token/:patientId', component: CreateToken, canActivate: [authGuard] },
      { path: 'documents/:patientId', component: PatientDocuments, canActivate: [authGuard]},
      { path: 'admin', component: Admin, canActivate: [adminGuard] },
      { path: 'patient-documents', component: PatientPicker, canActivate: [authGuard]},
    ],
  },
  { path: '**', redirectTo: '' }
];
