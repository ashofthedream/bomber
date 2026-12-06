import { Flight, FlightProgress, HistogramPoint } from '../models/flight';
import { FlightAction, FlightActions } from './flight.actions';
import { DEFAULT_GLOBAL_TEST_CASE_SETTINGS, FlightState, initialFlightState } from './flight.state';
import { TestApp } from '../../core/models/test-app';

export const flightReducers = (state = initialFlightState, action: FlightActions): FlightState => {
  switch (action.type) {
    case FlightAction.GetActiveFlightSuccess:
      let histogram: HistogramPoint[] = [];
      let progress: FlightProgress | null = null;

      if (action.flight) {
        //   console.log(action.flight.data);
        Object.values(action.flight.histogram)
            .forEach(byCarrier => histogram = Object.values(byCarrier));

        if (action.flight.progress) {
          Object.values(action.flight.progress)
              .forEach(byCarrier => progress = byCarrier);
        }
      }

      return {
        ...state,
        active: action.flight,
        histogram,
        progress
      };

    case FlightAction.ActiveFlightUpdated:
      return {
        ...state,
        active: {
          plan: action.plan,
          events: [],
          progress: null,
          histogram: []
        }
      };


    case FlightAction.FlightProgressUpdated:
      const newProgressFlight: Flight = {
        plan: {
          id: - 1,
          testApps: []
        },
        histogram: [],
        progress: null,
        events: []
      };

      return {
        ...state,
        active: state.active ? state.active : newProgressFlight,
        progress: action.progress
      };


    case FlightAction.FlightHistogramUpdated:
      const newHistogramFlight: Flight = {
        plan: {
          id: - 1,
          testApps: []
        },
        histogram: [],
        progress: null,
        events: []
      };

      return {
        ...state,
        active: state.active ? state.active : newHistogramFlight,
        histogram: action.points
      };

    case FlightAction.FlightLogUpdated:
      const newLogFlight: Flight = {
        plan: {
          id: - 1,
          testApps: []
        },
        histogram: [],
        progress: {},
        events: [action.event]
      };

      return {
        ...state,
        active: state.active ? { ...state.active, events: [...state.active.events, action.event] } : newLogFlight,
      };


    case FlightAction.GetAllFlightsSuccess:
      return {
        ...state,
        all: action.flights
      };

    case FlightAction.AddToFlight: {
      const currentPlan = state.createPlan.plan;
      const incoming = action.testCase;
      const appName = incoming.testApp ?? '';
      const suiteName = incoming.testSuite ?? '';
      const caseName = incoming.testCase ?? '';

      let planTestApps: TestApp[] = currentPlan.testApps
          .map(app => app.name !== appName ? app : {
            ...app,
            testSuites: app.testSuites
                .map(suite => suite.name !== suiteName ? suite : {
                  ...suite,
                  testCases: suite.testCases.some(tc => tc.name === caseName)
                      ? suite.testCases
                      : [...suite.testCases, {name: caseName, configuration: null}]
                })
          });

      if (!planTestApps.some(app => app.name === appName)) {
        planTestApps = [...planTestApps, {name: appName, testSuites: [{name: suiteName, testCases: [{name: caseName, configuration: null}]}]}];
      }
      const matchedApp = planTestApps.find(app => app.name === appName);
      if (matchedApp && !matchedApp.testSuites.some(suite => suite.name === suiteName)) {
        matchedApp.testSuites = [...matchedApp.testSuites, {name: suiteName, testCases: [{name: caseName, configuration: null}]}];
      }
      const matchedSuite = matchedApp ? matchedApp.testSuites.find(suite => suite.name === suiteName) : undefined;
      if (matchedSuite && !matchedSuite.testCases.some(tc => tc.name === caseName)) {
        matchedSuite.testCases = [...matchedSuite.testCases, {name: caseName, configuration: null}];
      }

      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          plan: {
            ...currentPlan,
            testApps: planTestApps
          }
        }
      };
    }

    case FlightAction.UpdateFlightPlanTestCaseConfig: {
      const configPlan = state.createPlan.plan;
      const configApps = configPlan.testApps
          .map(app => app.name !== action.testApp ? app : {
            ...app,
            testSuites: app.testSuites
                .map(suite => suite.name !== action.testSuite ? suite : {
                  ...suite,
                  testCases: suite.testCases
                      .map(testCase => testCase.name !== action.testCase ? testCase : {
                        ...testCase,
                        configuration: action.configuration as any
                      })
                })
          });

      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          plan: {
            ...configPlan,
            testApps: configApps
          }
        }
      };
    }

    case FlightAction.UpdateGlobalFlightPlanTestCaseConfig:
      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          globalConfiguration: action.configuration
        }
      };

    case FlightAction.RemoveFromFlight:
      const currentPlan = state.createPlan.plan;
      const testApps = currentPlan.testApps
          .map(app => app.name === action.testCase.testApp
              ? {
                  ...app,
                  testSuites: app.testSuites
                      .map(suite => suite.name === action.testCase.testSuite
                          ? { ...suite, testCases: suite.testCases.filter(testCase => testCase.name !== action.testCase.testCase) }
                          : suite)
                      .filter(suite => suite.testCases.length > 0)
                }
              : app)
          .filter(app => app.testSuites.length > 0);

      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          plan: {
            ...currentPlan,
            testApps
          }
        }
      };

    case FlightAction.MoveCaseInPlan: {
      const movePlan = state.createPlan.plan;
      const fromIdx = action.fromIdx;
      const toIdx = action.toIdx;
      if (fromIdx === toIdx || fromIdx < 0 || toIdx < 0) {
        return state;
      }
      const movedApps = movePlan.testApps
          .map(app => app.name !== action.testApp ? app : {
            ...app,
            testSuites: app.testSuites
                .map(suite => suite.name !== action.testSuite ? suite : {
                  ...suite,
                  testCases: (() => {
                    const cases = [...suite.testCases];
                    if (fromIdx >= cases.length || toIdx >= cases.length) {
                      return cases;
                    }
                    const moved = cases.splice(fromIdx, 1)[0];
                    cases.splice(toIdx, 0, moved);
                    return cases;
                  })()
                })
          });
      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          plan: {
            ...movePlan,
            testApps: movedApps
          }
        }
      };
    }

    case FlightAction.ApplyFlightPlanConfigToAll:
      const allPlan = state.createPlan.plan;
      const cfgApps = allPlan.testApps
          .map(app => ({...app, testSuites: app.testSuites.map(suite => ({...suite, testCases: suite.testCases.map(testCase => ({...testCase, configuration: action.configuration as any}))}))}));
      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          globalConfiguration: action.configuration,
          plan: {
            ...allPlan,
            testApps: cfgApps
          }
        }
      };

    case FlightAction.CancelCreatedFlight:
      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          plan: {
            testApps: []
          }
        }
      };

    case FlightAction.ResetFlightPlanSettings:
      const cleanedApps = state.createPlan.plan.testApps
          .map(app => ({...app, testSuites: app.testSuites.map(suite => ({...suite, testCases: suite.testCases.map(testCase => ({...testCase, configuration: null}))}))}));
      return {
        ...state,
        createPlan: {
          ...state.createPlan,
          globalConfiguration: DEFAULT_GLOBAL_TEST_CASE_SETTINGS,
          plan: {
            ...state.createPlan.plan,
            testApps: cleanedApps
          }
        }
      };

    default:
      return state;
  }
};
