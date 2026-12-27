import { provideRouter, RouteReuseStrategy, Routes, withHashLocation } from '@angular/router';
import { IonicRouteStrategy } from '@ionic/angular/ionic-route-strategy';
import { provideIonicAngular } from '@ionic/angular/provide';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideAnimations } from '@angular/platform-browser/animations';
import { AppComponent } from './app/app.component';

const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', loadComponent: () => import('./app/home/home.page').then(m => m.HomePage) },
];

bootstrapApplication(AppComponent, {
  providers: [
    provideIonicAngular(),
    provideRouter(routes, withHashLocation()),
    { provide: RouteReuseStrategy, useClass: IonicRouteStrategy },
    provideAnimations(),
  ],
}).catch((err) => console.error(err));
