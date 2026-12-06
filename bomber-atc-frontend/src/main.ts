import { provideZoneChangeDetection } from "@angular/core";
import { platformBrowserDynamic } from '@angular/platform-browser-dynamic';
import { AtcModule } from './app/atc.module';

platformBrowserDynamic()
  .bootstrapModule(AtcModule, { applicationProviders: [provideZoneChangeDetection()], })
  .catch((err) => console.error(err));
