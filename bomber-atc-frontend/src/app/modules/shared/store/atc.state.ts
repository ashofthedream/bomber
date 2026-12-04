import { CoreState, initialCoreState } from '../../core/store/core.state';
import { CarrierState, initialCarrierState } from '../../carrier/store/carrier.state';
import { FlightState, initialFlightState } from '../../flight/store/flight.state';
import { initialUserState, UserState } from './user.state';

export interface AtcState {
  core: CoreState;
  users: UserState;
  carriers: CarrierState;
  flights: FlightState;
}

export const initialAtcState: AtcState = {
  core: initialCoreState,
  users: initialUserState,
  carriers: initialCarrierState,
  flights: initialFlightState
};
