import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { TestApp } from '../../core/models/test-app';
import { Carrier } from '../../carrier/models/carrier';
import { RestService } from '../../shared/services/rest.service';
import { Flight } from '../models/flight';
import { TestFlight } from '../models/test-flight';

// inbound adapter: server wire plan is {flightId, testSuites:[{name,testCases:[...]}]},
// store/view model is TestFlight {id, testApps:[{name,testSuites:[...]}]}.
export function serverPlanToDisplay(p: any): TestFlight {
  const suites = Array.isArray(p?.testSuites) ? (p.testSuites as any[]) : [];
  return {
    id: p?.flightId ?? p?.id,
    testApps: suites.map(s => ({ name: s.name, testSuites: [s] })),
  };
}

@Injectable({
  providedIn: 'root'
})
export class FlightService {

  constructor(private readonly rest: RestService) {
  }

  public geAll(): Observable<Flight[]> {
    return this.rest.post(`flights/all`)
        .pipe(map((flights: any[]) => (flights || []).map(f => ({...f, plan: serverPlanToDisplay(f?.plan)}))));
  }

  public getActive(): Observable<Flight> {
    return this.rest.post(`flights/active`)
        .pipe(map((f: any) => ({...f, plan: serverPlanToDisplay(f?.plan)} as Flight)));
  }


  public startFlight(carriers: string[], flight: TestFlight): Observable<any> {
    return this.rest.post(`flights/start`, {carriers, plan: {flightId: flight.id, testSuites: flight.testApps.flatMap(app => app.testSuites)}});
  }

  public start(carrier: Carrier, app: TestApp): Observable<any> {
    return this.rest.post(`flights/${carrier.id}/applications/${app.name}/start`);
  }


  public stopAll(): Observable<any> {
    return this.rest.post(`flights/stop`);
  }

  public stop(carrier: Carrier, app: TestApp): Observable<any> {
    return this.rest.post(`flights/${carrier.id}/applications/${app.name}/stop`);
  }
}
