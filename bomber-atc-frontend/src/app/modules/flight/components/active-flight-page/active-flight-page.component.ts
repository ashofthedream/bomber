import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { AtcState } from '../../../shared/store/atc.state';
import { GetActiveFlight } from '../../store/flight.actions';
import { activeFlight, activeFlightHistogram } from '../../store/flight.selectors';

@Component({
  standalone: false,
  selector: 'atc-flight-active',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './active-flight-page.component.html'
})
export class ActiveFlightPageComponent implements OnInit {
  flight = this.store.select(activeFlight);
  histogram = this.store.select(activeFlightHistogram);

  constructor(private readonly store: Store<AtcState>) {
  }

  ngOnInit(): void {
    this.store.dispatch(new GetActiveFlight());
  }
}
