import { CoreAction, CoreActions } from './core.actions';
import { CoreState, initialCoreState } from './core.state';


export const coreReducers = (state = initialCoreState, action: CoreActions): CoreState => {
  switch (action.type) {
    case CoreAction.Select:
      return {
        ...state
      };

    default:
      return state;
  }
};
