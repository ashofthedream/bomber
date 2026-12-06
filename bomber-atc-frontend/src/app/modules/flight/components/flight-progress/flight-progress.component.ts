import { Component, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { AtcState } from '../../../shared/store/atc.state';
import { activeFlightProgress } from '../../store/flight.selectors';

@Component({
  standalone: false,
  selector: 'atc-flight-progress',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './flight-progress.component.html'
})
export class FlightProgressComponent {
  progress = this.store.select(activeFlightProgress);

  constructor(private readonly store: Store<AtcState>) {
  }
}
