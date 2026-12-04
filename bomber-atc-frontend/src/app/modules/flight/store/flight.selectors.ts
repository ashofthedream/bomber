import { createSelector } from '@ngrx/store';
import { applications } from '../../core/store/app.selectors';
import { AppTreeNode } from '../../core/store/app.state';
import { AtcState } from '../../shared/store/atc.state';
import { TestFlight } from '../models/test-flight';
import { FlightState } from './flight.state';

const flightsState = (state: AtcState) => state.flights;

export const activeFlight = createSelector(flightsState, state => state.active);
export const activeFlightLog = createSelector(activeFlight, flight => flight?.events ? flight.events : []);
export const hasActiveFlight = createSelector(activeFlight, flight => !!flight);
export const hasNoActiveFlight = createSelector(hasActiveFlight, has => !has);

export const activeFlightHistogram = createSelector(flightsState, state => state.histogram);
export const activeFlightProgress = createSelector(flightsState, state => state.progress);

export const allFlights = createSelector(flightsState, state => state.all);

export const flightStateCreator = (record: any): any => ({
  flightId: record?.plan?.flightId ?? 0,
  startedAt: record?.events?.[0]?.timestamp ?? null,
  state: record?.plan ? 'plan' : 'empty',
  name: record?.plan?.testApps?.map((a: any) => a.name).join(', ') ?? '',
  testApps: record?.plan?.testApps ?? [],
  progress: record?.progress ?? null,
  histogram: record?.histogram ?? null,
  events: record?.events ?? [],
  configuration: record?.configuration && Object.keys(record.configuration ?? {}).length ? record.configuration : null
});

export const allFlights$ = createSelector(allFlights, (records$: any) => {
  if (!records$ || records$ === null) {
    return [];
  }
  if (Array.isArray(records$)) {
    return records$.map(flightStateCreator);
  }
  if (records$.flights && Array.isArray(records$.flights)) {
    return records$.flights.map(flightStateCreator);
  }
  return records$.flights ?? [];
});

export const latestFlights$ = createSelector(allFlights$, (flights: any[]) => (flights ?? []).slice().sort((a: any, b: any) => (b.startedAt ?? 0) - (a.startedAt ?? 0)).slice(0, 5));

export const createPlanState = createSelector(flightsState, state => state.createPlan);

export const createdFlightPlan = createSelector(createPlanState, state => state.plan);

export const defaultFlightPlan = createSelector(applications, (apps: AppTreeNode[]): TestFlight => {
  return {
    testApps: apps.map(app => {
      return {
        name: app.key,
        testSuites: app.children.map(testSuite => {
          return {
            name: testSuite.key,
            testCases: testSuite.children.map(testCase => {
              return {
                name: testCase.key,
                configuration: null
              };
            })
          };
        })
      };
    })
  };
});

export const createdFlightPlanApps = createSelector(createdFlightPlan, plan => plan.testApps);
export const createdFlightPlanGlobalConfiguration = createSelector(createPlanState, state => state.globalConfiguration);
export const flightCanBeStarted = createSelector(createPlanState, state => state.plan?.testApps?.length > 0);
export const flightCanNotBeStarted = createSelector(flightCanBeStarted, state => !state);