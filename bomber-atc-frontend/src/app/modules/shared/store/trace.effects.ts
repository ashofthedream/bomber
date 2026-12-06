import { Injectable } from '@angular/core';
import { Actions, createEffect } from '@ngrx/effects';
import { EMPTY } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';

@Injectable()
export class TraceEffects {

  constructor(private readonly actions: Actions) {
  }

  readonly trace$ = createEffect(() => this.actions
      .pipe(
          tap(action => console.log('action', action)),
          switchMap(() => EMPTY)
      ), { dispatch: false });
}
