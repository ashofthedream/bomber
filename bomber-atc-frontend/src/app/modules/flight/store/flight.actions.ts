import { Action } from '@ngrx/store';
import { AppTreeNode } from '../../core/store/app.state';
import { Flight, FlightProgress, HistogramPoint, SinkEvent } from '../models/flight';
import { TestFlight } from '../models/test-flight';
import { TestFlightPlan } from '../models/test-flight-plan';


export interface TestCaseSettings {
  settings: {
    threads: number;
    duration: number;
    iterations: number
  }
}

export enum FlightAction {
  StartDefaultFlight = '[Flight] Start All',
  CancelCreatedFlight = '[Flight] Cancel Created Flight',
  StartCreatedFlight = '[Flight] Start Created Flight',
  StartFlight = '[Flight] Start Flight',
  StartFlightSuccess = '[Flight] Start Flight Success',

  StopFlight = '[Flight] Stop Flight',
  StopFlightSuccess = '[Flight] Stop Flight Success',

  GetActiveFlight = '[Flight] Get Active Flight',
  GetActiveFlightSuccess = '[Flight] Get Active Flight Success',

  GetAllFlights = '[Flight] Get All Flights',
  GetAllFlightsSuccess = '[Flight] Get All Flights Success',

  AddToFlight = '[Flight] Add to Flight',
  RemoveFromFlight = '[Flight] Remove From Flight',
  UpdateFlightPlanTestCaseConfig = '[Flight] Update Flight Plan Test Case Config',
  UpdateGlobalFlightPlanTestCaseConfig = '[Flight] Update Global Flight Plan Test Case Config',
  MoveCaseInPlan = '[Flight] Move Case In Plan',
  ApplyFlightPlanConfigToAll = '[Flight] Apply Flight Plan Config To All',
  ResetFlightPlanSettings = '[Flight] Reset Flight Plan Settings',
  ToggleCarrier = '[Flight] Toggle Carrier',

  FlightProgressUpdated = '[Flight] Flight Progress Updated',
  FlightHistogramUpdated = '[Flight] Flight Histogram Updated',
  FlightLogUpdated = '[Flight] Flight Loo Updated',
  ActiveFlightUpdated = '[Flight] Flight Updated'
}

export type FlightActions =
    CancelCreatedFlight | StartDefaultFlight | StartCreatedFlight | StartFlight | StartFlightSuccess |
    StopFlight | StopFlightSuccess |
    GetActiveFlight | GetActiveFlightSuccess |
    GetAllFlights | GetAllFlightsSuccess |
    AddToFlight | RemoveFromFlight | UpdateFlightPlanTestCaseConfig | UpdateGlobalFlightPlanTestCaseConfig |
    MoveCaseInPlan | ApplyFlightPlanConfigToAll | ResetFlightPlanSettings |
    ActiveFlightUpdated | FlightProgressUpdated | FlightHistogramUpdated | FlightLogUpdated;


export class StartDefaultFlight implements Action {
  public readonly type = FlightAction.StartDefaultFlight;
}

export class StartCreatedFlight implements Action {
  public readonly type = FlightAction.StartCreatedFlight;
}

export class CancelCreatedFlight implements Action {
  public readonly type = FlightAction.CancelCreatedFlight;
}

export class StartFlight implements Action {
  public readonly type = FlightAction.StartFlight;

  public constructor(public readonly flight: TestFlight) {
  }
}

export class StartFlightSuccess implements Action {
  public readonly type = FlightAction.StartFlightSuccess;

  public constructor(public readonly flightId: number) {
  }
}


export class StopFlight implements Action {
  public readonly type = FlightAction.StopFlight;
}

export class StopFlightSuccess implements Action {
  public readonly type = FlightAction.StopFlightSuccess;
}


export class GetActiveFlight implements Action {
  public readonly type = FlightAction.GetActiveFlight;
}

export class GetActiveFlightSuccess implements Action {
  public readonly type = FlightAction.GetActiveFlightSuccess;

  public constructor(public readonly flight: Flight) {
  }
}


export class GetAllFlights implements Action {
  public readonly type = FlightAction.GetAllFlights;
}

export class GetAllFlightsSuccess implements Action {
  public readonly type = FlightAction.GetAllFlightsSuccess;

  public constructor(public readonly flights: Flight[]) {
  }
}


export interface TestCaseRef {
  testApp: string;
  testSuite: string | null;
  testCase: string | null;
}

export class AddToFlight implements Action {
  public readonly type = FlightAction.AddToFlight;

  public constructor(public readonly testCase: TestCaseRef) {
  }
}

export class RemoveFromFlight implements Action {
  public readonly type = FlightAction.RemoveFromFlight;

  public constructor(public readonly testCase: TestCaseRef) {
  }
}

export class UpdateFlightPlanTestCaseConfig implements Action {
  public readonly type = FlightAction.UpdateFlightPlanTestCaseConfig;

  public constructor(
      public readonly testApp: string,
      public readonly testSuite: string,
      public readonly testCase: string,
      public readonly configuration: TestCaseSettings
  ) {
  }
}

export class UpdateGlobalFlightPlanTestCaseConfig implements Action {
  public readonly type = FlightAction.UpdateGlobalFlightPlanTestCaseConfig;

  public constructor(public readonly configuration: TestCaseSettings) {
  }
}

export class MoveCaseInPlan implements Action {
  public readonly type = FlightAction.MoveCaseInPlan;

  public constructor(
      public readonly testApp: string,
      public readonly testSuite: string,
      public readonly fromIdx: number,
      public readonly toIdx: number
  ) {
  }
}

export class ApplyFlightPlanConfigToAll implements Action {
  public readonly type = FlightAction.ApplyFlightPlanConfigToAll;

  public constructor(public readonly configuration: TestCaseSettings) {
  }
}

export class ResetFlightPlanSettings implements Action {
  public readonly type = FlightAction.ResetFlightPlanSettings;
}


export class ToggleCarrier implements Action {
  public readonly type = FlightAction.ToggleCarrier;

  public constructor(public readonly id: string) {
  }
}


export class FlightProgressUpdated implements Action {
  public readonly type = FlightAction.FlightProgressUpdated;

  public constructor(public readonly progress: FlightProgress) {
  }
}

export class FlightHistogramUpdated implements Action {
  public readonly type = FlightAction.FlightHistogramUpdated;

  public constructor(public readonly points: HistogramPoint[]) {
  }
}

export class FlightLogUpdated implements Action {
  public readonly type = FlightAction.FlightLogUpdated;

  public constructor(public readonly event: SinkEvent) {
  }
}

export class ActiveFlightUpdated implements Action {
  public readonly type = FlightAction.ActiveFlightUpdated;

  public constructor(public readonly plan: TestFlightPlan) {
  }
}
