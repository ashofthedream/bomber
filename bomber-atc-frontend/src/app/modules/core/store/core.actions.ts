import { Action } from '@ngrx/store';

export enum CoreAction {
  Select = '[Core] Select Test Case'
}

export type CoreActions = Select;


export class Select implements Action {
  public readonly type = CoreAction.Select;
}
