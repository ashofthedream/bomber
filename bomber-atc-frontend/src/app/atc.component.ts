import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { isAuthenticated } from './modules/auth/store/auth.selectors';
import { AtcState } from './modules/shared/store/atc.state';
import { GetUser } from './modules/shared/store/user.actions';

@Component({
  standalone: false,
  selector: 'atc-root',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './atc.component.html',
  styleUrls: ['./atc.component.css']
})
export class AtcComponent implements OnInit {

  authenticated = this.store.select(isAuthenticated);

  constructor(private readonly store: Store<AtcState>) {
  }

  ngOnInit() {
    this.store.dispatch(new GetUser());
  }
}
