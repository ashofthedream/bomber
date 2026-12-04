import {Component, ChangeDetectionStrategy, OnInit} from '@angular/core';
import {Store} from '@ngrx/store';
import {AtcState} from '../../../shared/store/atc.state';
import {latestFlights$} from '../../store/flight.selectors';
import {GetAllFlights} from '../../store/flight.actions';

@Component({
  standalone: false,
  selector: 'atc-flights-latest-card',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './latest-flights-card.component.html'
})
export class LatestFlightsCardComponent implements OnInit {
  latestFlights$ = this.store.select(latestFlights$);

  constructor(private store: Store<AtcState>) {
  }

  ngOnInit(): void {
    this.store.dispatch(new GetAllFlights());
  }
}
