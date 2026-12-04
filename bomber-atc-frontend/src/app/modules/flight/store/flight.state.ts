import { Flight, FlightProgress, HistogramPoint } from '../models/flight';
import { TestFlightPlan } from '../models/test-flight-plan';
import { TestCaseSettings } from './flight.actions';

export interface CreatePlanState {
  carriers: string[];
  plan: TestFlightPlan;
  globalConfiguration: TestCaseSettings | null;
}

export const DEFAULT_GLOBAL_TEST_CASE_SETTINGS: TestCaseSettings = {
  settings: {threads: 1, duration: 10, iterations: 25}
};

export interface FlightState {
  active: Flight | null;
  all: Flight[];
  createPlan: CreatePlanState;
  histogram: HistogramPoint[];
  progress: FlightProgress | null;
}



export const initialFlightState: FlightState = {
  active: null,
  all: [],
  createPlan: {
    carriers: [],
    plan: {
      testApps: []
    },
    globalConfiguration: null
  },
  histogram: [],
  progress: null
};
