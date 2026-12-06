import { Injectable } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { Store } from '@ngrx/store';
import { catchError, map, switchMap, withLatestFrom } from 'rxjs/operators';
import { EMPTY } from 'rxjs';
import { activeCarrierIds } from '../../carrier/store/carrier.selectors';
import { WebSocketService } from '../../shared/services/web-socket.service';
import { AtcState } from '../../shared/store/atc.state';
import { FlightService } from '../services/flight.service';
import {
  ActiveFlightUpdated,
  FlightAction,
  FlightHistogramUpdated,
  FlightLogUpdated,
  FlightProgressUpdated,
  GetActiveFlightSuccess,
  GetAllFlights,
  GetAllFlightsSuccess,
  StartFlight,
  StartFlightSuccess,
  StopFlight,
  StopFlightSuccess
} from './flight.actions';
import { createdFlightPlan, defaultFlightPlan, createdFlightPlanGlobalConfiguration } from './flight.selectors';
import { serverPlanToDisplay } from '../services/flight.service';

@Injectable()
export class FlightEffects {

  constructor(private readonly webSocketService: WebSocketService,
              private readonly flightService: FlightService,
              private readonly actions: Actions,
              private readonly store: Store<AtcState>) {
  }

  readonly startFlightWithDefaultPlan$ = createEffect(() => this.actions
      .pipe(
          ofType(FlightAction.StartDefaultFlight),
          withLatestFrom(this.store.select(defaultFlightPlan)),
          map(([action, flight]) => new StartFlight(flight)),
      ));

  readonly startFlightWithCreatedPlan$ = createEffect(() => this.actions
      .pipe(
          ofType(FlightAction.StartCreatedFlight),
          withLatestFrom(this.store.select(createdFlightPlan), this.store.select(createdFlightPlanGlobalConfiguration)),
          map(([action, plan, globalConfiguration]) => {
            const bakedFlight = globalConfiguration
                ? {
                    testApps: plan.testApps.map(app => ({
                      ...app,
                      testSuites: app.testSuites.map(suite => ({
                        ...suite,
                        testCases: suite.testCases.map(testCase => testCase.configuration
                            ? testCase
                            : { ...testCase, configuration: globalConfiguration })
                      }))
                    }))
                  }
                : plan;
            return new StartFlight(bakedFlight as any);
          }
        )
      )
  );

  readonly startFlight$ = createEffect(() => this.actions
      .pipe(
          ofType<StartFlight>(FlightAction.StartFlight),
          withLatestFrom(this.store.select(activeCarrierIds)),
          switchMap(([action, carriers]) => this.flightService.startFlight(carriers, action.flight)
              .pipe(catchError(() => EMPTY))),
          map(response => new StartFlightSuccess(response.id))
      ));

  readonly stopFlight$ = createEffect(() => this.actions
      .pipe(
          ofType<StopFlight>(FlightAction.StopFlight),
          switchMap(action => this.flightService.stopAll()
              .pipe(catchError(() => EMPTY))),
          map(response => new StopFlightSuccess())
      ));

  readonly getActiveFlightByWebSocket$ = createEffect(() => this.webSocketService.activeFlight()
      .pipe(
          map(plan => new ActiveFlightUpdated(serverPlanToDisplay(plan)))
      ));

  readonly getActiveFlightProgressByWebSocket$ = createEffect(() => this.webSocketService.activeFlightProgress()
      .pipe(
          map(progress => new FlightProgressUpdated(progress))
      ));

  readonly getActiveFlightHistogramByWebSocket$ = createEffect(() => this.webSocketService.activeFlightHistogram()
      .pipe(
          map(points => new FlightHistogramUpdated(points))
      ));

  readonly getActiveFlightLogByWebSocket$ = createEffect(() => this.webSocketService.activeFlightLog()
      .pipe(
          map(logs => new FlightLogUpdated(logs))
      ));

  readonly getActiveFlight$ = createEffect(() => this.actions
      .pipe(
          ofType(FlightAction.GetActiveFlight),
          switchMap(() => this.flightService.getActive()
              .pipe(catchError(() => EMPTY))),
          map(flight => new GetActiveFlightSuccess(flight))
      ));

  readonly getAllFlights$ = createEffect(() => this.actions
      .pipe(
          ofType(FlightAction.GetAllFlights),
          switchMap(() => this.flightService.geAll()
              .pipe(catchError(() => EMPTY))),
          map((flights: any) => new GetAllFlightsSuccess(flights))
      ));
}
