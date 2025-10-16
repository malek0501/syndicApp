import { ApplicationConfig, importProvidersFrom, APP_INITIALIZER } from '@angular/core';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import {
  provideRouter,
  withEnabledBlockingInitialNavigation,
  withInMemoryScrolling,
  withRouterConfig,
  withViewTransitions,
} from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { DropdownModule, SidebarModule } from '@coreui/angular';
import { IconSetService } from '@coreui/icons-angular';
import { cilBell, cilCommentSquare, cilContrast, cilCreditCard, cilEnvelopeOpen, cilFile, cilList, cilMenu, cilMoon, cilSettings, cilSun, cilTask, cilUser, cilUserPlus, cilAccountLogout, cilBuilding, cilLocationPin, cilBug } from '@coreui/icons';
import { routes } from './app.routes';
import { jwtInterceptor } from './interceptors/jwt.interceptor';
import { AuthService } from './services/auth.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes,
      withRouterConfig({ onSameUrlNavigation: 'reload' }),
      withInMemoryScrolling({
        scrollPositionRestoration: 'top',
        anchorScrolling: 'enabled',
      }),
      withEnabledBlockingInitialNavigation(),
      withViewTransitions()
    ),
    provideHttpClient(withInterceptors([jwtInterceptor])),
    importProvidersFrom(SidebarModule, DropdownModule),
    {
      provide: IconSetService,
      useFactory: () => {
        const iconSet = new IconSetService();
        iconSet.icons = {
          ...iconSet.icons,
          cilBell,
          cilCommentSquare,
          cilContrast,
          cilCreditCard,
          cilEnvelopeOpen,
          cilFile,
          cilList,
          cilMenu,
          cilMoon,
          cilSettings,
          cilSun,
          cilTask,
          cilUser,
          cilUserPlus,
          cilAccountLogout,
          cilBuilding,
          cilLocationPin,
          cilBug
        };
        return iconSet;
      }
    },
    provideAnimationsAsync(),
    {
      provide: APP_INITIALIZER,
      useFactory: (authService: AuthService) => () => authService.loadUser(authService.getToken() || '').toPromise(),
      deps: [AuthService],
      multi: true
    }
  ],
};
