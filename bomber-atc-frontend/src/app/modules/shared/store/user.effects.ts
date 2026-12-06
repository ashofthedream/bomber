import { Injectable } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { map, switchMap } from 'rxjs/operators';
import { UserService } from '../services/user.service';
import { GetUser, GetUserSuccess, UserAction } from './user.actions';

@Injectable()
export class UserEffects {

  constructor(private readonly userService: UserService,
              private readonly actions: Actions) {
  }

  readonly getUser$ = createEffect(() => this.actions
      .pipe(
          ofType<GetUser>(UserAction.GetUser),
          switchMap(act => this.userService.getUser()),
          map(user => new GetUserSuccess(user))
      ));
}
