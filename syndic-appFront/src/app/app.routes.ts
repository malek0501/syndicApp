import { Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { RegisterResidentComponent } from './views/pages/register-resident/register-resident.component';

export const routes: Routes = [
  { path: 'register-resident', component: RegisterResidentComponent },
  // Public routes (no authentication required)
  {
    path: 'login',
    loadComponent: () => import('./views/pages/login/login.component').then(m => m.LoginComponent),
    data: { title: 'Login Page' }
  },
  {
    path: 'register',
    loadComponent: () => import('./views/pages/register/register.component').then(m => m.RegisterComponent),
    data: { title: 'Register Page' }
  },
  {
    path: '404',
    loadComponent: () => import('./views/pages/page404/page404.component').then(m => m.Page404Component),
    data: { title: 'Page 404' }
  },
  {
    path: '500',
    loadComponent: () => import('./views/pages/page500/page500.component').then(m => m.Page500Component),
    data: { title: 'Page 500' }
  },

  // Protected routes with layout
  {
    path: '',
    loadComponent: () => import('./layout').then(m => m.DefaultLayoutComponent),
    canActivate: [AuthGuard], // Protect all child routes
    data: { title: 'Home' },
    children: [
      {
        path: '',
        redirectTo: 'dashboard-admin',
        pathMatch: 'full'
      },
      /*{
        path: 'dashboard',
        loadChildren: () => import('./views/dashboard/routes').then(m => m.routes),
        data: { title: 'Dashboard' }
      },*/
      {
        path: 'theme',
        loadChildren: () => import('./views/theme/routes').then(m => m.routes),
        data: { title: 'Theme' }
      },
      {
        path: 'base',
        loadChildren: () => import('./views/base/routes').then(m => m.routes),
        data: { title: 'Base' }
      },
      {
        path: 'buttons',
        loadChildren: () => import('./views/buttons/routes').then(m => m.routes),
        data: { title: 'Buttons' }
      },
      {
        path: 'forms',
        loadChildren: () => import('./views/forms/routes').then(m => m.routes),
        data: { title: 'Forms' }
      },
      {
        path: 'icons',
        loadChildren: () => import('./views/icons/routes').then(m => m.routes),
        data: { title: 'Icons' }
      },
      {
        path: 'notifications',
        loadChildren: () => import('./views/notifications/routes').then(m => m.routes),
        data: { title: 'Notifications' }
      },
      {
        path: 'widgets',
        loadChildren: () => import('./views/widgets/routes').then(m => m.routes),
        data: { title: 'Widgets' }
      },
      {
        path: 'charts',
        loadChildren: () => import('./views/charts/routes').then(m => m.routes),
        data: { title: 'Charts' }
      },
      {
        path: 'pages',
        loadChildren: () => import('./views/pages/routes').then(m => m.routes),
        data: { title: 'Pages' }
      },
      {
        path: 'dashboard-syndic',
        loadComponent: () => import('./views/pages/dashboard-syndic/dashboard-syndic.component').then(m => m.DashboardSyndicComponent),
        data: { title: 'Syndic Dashboard' }
      },
      {
        path: 'dashboard-resident',
        loadComponent: () => import('./views/pages/dashboard-resident/dashboard-resident.component').then(m => m.DashboardResidentComponent),
        data: { title: 'Resident Dashboard' }
      },
      {
        path: 'resident-profile',
        loadComponent: () => import('./views/pages/resident-profile/resident-profile.component').then(m => m.ResidentProfileComponent),
        data: { title: 'Resident Profile' }
      },
      {
        path: 'syndic-profile',
        loadComponent: () => import('./views/pages/syndic-profile/syndic-profile.component').then(m => m.SyndicProfileComponent),
        data: { title: 'Syndic Profile' }
      },
      {
        path: 'dashboard-admin',
        loadComponent: () => import('./views/pages/dashboard-admin/dashboard-admin.component').then(m => m.DashboardAdminComponent),
        data: { title: 'Admin Dashboard' }
      },
      {
        path: 'admin-profile',
        loadComponent: () => import('./views/pages/admin-profile/admin-profile.component').then(m => m.AdminProfileComponent),
        data: { title: 'Admin Profile' }
      },
      {
        path: 'register-resident',
        loadComponent: () => import('./views/pages/register-resident/register-resident.component').then(m => m.RegisterResidentComponent),
        data: { title: 'Register Resident' }
      },
      {
        path: 'register-syndic',
        loadComponent: () => import('./views/pages/register-syndic/register-syndic.component').then(m => m.RegisterSyndicComponent),
        data: { title: 'Register Syndic' }
      },
      {
        path: 'create-residence',
        loadComponent: () => import('./views/pages/create-residence/create-residence.component').then(m => m.ResidenceComponent),
        data: { title: 'Create Residence' }
      },
      {
        path: 'create-reunion',
        loadComponent: () => import('./views/pages/create-reunion/create-reunion.component').then(m => m.CreateReunionComponent),
        data: { title: 'Create Reunion' }
      },
      {
        path: 'reunion/:id',
        loadComponent: () => import('./views/pages/reunion-page/reunion-page.component').then(m => m.ReunionPageComponent),
        data: { title: 'Reunion Details' }
      },
      {
        path: 'resolution/:id',
        loadComponent: () => import('./views/pages/resolution-page/resolution-page.component').then(m => m.ResolutionPageComponent),
        data: { title: 'Resolution Details' }
      },
      {
        path: 'residence/:id',
        loadComponent: () => import('./views/pages/residence-page/residence-page.component').then(m => m.ResidencePageComponent),
        data: {title: 'Residence Details'}

      },
      {
        path: 'resident/:id',
        loadComponent: () => import('./views/pages/resident-page/resident-page.component').then(m => m.ResidentPageComponent),
        data: {title: 'Resident Details'}

      },
      {
        path: 'resident-incidents',
        loadComponent: () => import('./views/pages/resident-incidents/resident-incidents.component').then(m => m.ResidentIncidentsComponent),
        data: { title: 'My Incidents' }
      },
      {
        path: 'syndic-incidents',
        loadComponent: () => import('./views/pages/syndic-incidents/syndic-incidents.component').then(m => m.SyndicIncidentsComponent),
        data: { title: 'Incident Management' }
      },
      {
        path: 'syndic-management',
        loadComponent: () => import('./views/pages/syndic-management/syndic-management.component').then(m => m.SyndicManagementComponent),
        data: { title: 'Syndic Management' }
      }

    ]
  },

  // Wildcard route
  { path: '**', redirectTo: '/login' }
];
