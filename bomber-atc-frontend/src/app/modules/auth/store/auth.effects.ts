import { AuthService } from '../services/auth.service';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { map, switchMap, tap } from 'rxjs/operators';
import { AuthAction, Login, LoginSuccess, LogoutSuccess } from './auth.actions';
import { Injectable } from '@angular/core';
import { GetUserSuccess } from '../../shared/store/user.actions';

@Injectable()
export class AuthEffects {

  constructor(private readonly authService: AuthService,
              private readonly actions: Actions) {
  }

  readonly login$ = createEffect(() => this.actions
      .pipe(
          ofType<Login>(AuthAction.Login),
          switchMap(act => this.authService.login(act.login)),
          map(user => new LoginSuccess(user))
      ));

  readonly loginSuccess$ = createEffect(() => this.actions
      .pipe(
          ofType<LoginSuccess>(AuthAction.LoginSuccess),
          tap(act => this.authService.loginSuccessful(act.user)),
          map(act => new GetUserSuccess(act.user))
      ));

  readonly logout$ = createEffect(() => this.actions
      .pipe(
          ofType(AuthAction.Logout),
          switchMap(act => this.authService.logout()),
          map(success => new LogoutSuccess())
      ));

  readonly logoutSuccess$ = createEffect(() => this.actions
      .pipe(
          ofType(AuthAction.LogoutSuccess),
          tap(success => this.authService.logoutSuccessful()),
          map(act => new GetUserSuccess(null))
      ));
}
