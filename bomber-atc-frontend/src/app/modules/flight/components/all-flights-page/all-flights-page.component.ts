import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { AtcState } from '../../../shared/store/atc.state';
import { GetAllFlights } from '../../store/flight.actions';
import { allFlights } from '../../store/flight.selectors';

@Component({
  standalone: false,
  selector: 'atc-flight-all',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './all-flights-page.component.html'
})
export class AllFlightsPageComponent implements OnInit {

  flights = this.store.select(allFlights);

  firstCarrierKeyOf(progress: {[k:string]:any}|null|undefined): string|null {
    if (!progress) return null;
    const ks = Object.keys(progress);
    return ks.length ? ks[0] : null;
  }

  carrierProgressOf(f: any): any {
    const k = this.firstCarrierKeyOf(f && f.progress);
    return k ? f.progress[k] : null;
  }

  constructor(private readonly store: Store<AtcState>) {
  }

  ngOnInit(): void {
    this.store.dispatch(new GetAllFlights());
  }
}