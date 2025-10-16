import { Component, OnInit } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { NgScrollbar } from 'ngx-scrollbar';
import { CommonModule } from '@angular/common';

import { IconDirective } from '@coreui/icons-angular';
import {
  ContainerComponent,
  INavData,
  ShadowOnScrollDirective,
  SidebarBrandComponent,
  SidebarComponent,
  SidebarFooterComponent,
  SidebarHeaderComponent,
  SidebarNavComponent,
  SidebarToggleDirective,
  SidebarTogglerDirective
} from '@coreui/angular';

import { DefaultFooterComponent, DefaultHeaderComponent } from './';
import { navItems } from './_nav';
import { AuthService } from '../../services/auth.service';

function isOverflown(element: HTMLElement) {
  return (
    element.scrollHeight > element.clientHeight ||
    element.scrollWidth > element.clientWidth
  );
}

@Component({
  selector: 'app-dashboard',
  templateUrl: './default-layout.component.html',
  styleUrls: ['./default-layout.component.scss'],
  imports: [
    CommonModule,
    SidebarComponent,
    SidebarHeaderComponent,
    SidebarBrandComponent,
    SidebarNavComponent,
    SidebarFooterComponent,
    SidebarToggleDirective,
    SidebarTogglerDirective,
    ContainerComponent,
    DefaultFooterComponent,
    DefaultHeaderComponent,
    IconDirective,
    NgScrollbar,
    RouterOutlet,
    RouterLink,
    ShadowOnScrollDirective
  ]
})
export class DefaultLayoutComponent implements OnInit {
  public navItems: INavData[] = [];

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    // Subscribe to user changes to update navigation dynamically
    this.authService.user$.subscribe(user => {
      this.loadNavigation();
    });
  }

  private loadNavigation(): void {
    const userRole = this.authService.getUserRole();
    
    // Start with base navigation
    this.navItems = [...navItems];

    // Add role-specific navigation items
    if (userRole === 'syndic') {
      const incidentsNavItem: INavData = {
        name: 'Gestion des Incidents',
        url: '/syndic-incidents',
        iconComponent: { name: 'cil-bug' },
        badge: {
          color: 'warning',
          text: 'NOUVEAU'
        }
      };
      
      // Insert after dashboard (index 1)
      this.navItems.splice(1, 0, incidentsNavItem);
    } else if (userRole === 'resident') {
      const myIncidentsNavItem: INavData = {
        name: 'Mes Incidents',
        url: '/resident-incidents',
        iconComponent: { name: 'cil-bug' },
        badge: {
          color: 'info',
          text: 'NOUVEAU'
        }
      };
      
      // Insert after dashboard (index 1)
      this.navItems.splice(1, 0, myIncidentsNavItem);
    }
  }
}
