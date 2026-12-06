import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { Store } from '@ngrx/store';
import { AtcState } from '../../../shared/store/atc.state';
import { GetActiveCarriers } from '../../store/carrier.actions';
import { activeCarriers, hasActiveCarriers } from '../../store/carrier.selectors';

@Component({
  standalone: false,
  selector: 'atc-carriers-active-list-card',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './active-carriers-list-card.component.html'
})
export class ActiveCarriersListCardComponent implements OnInit {

  hasCarriers = this.store.select(hasActiveCarriers);
  carriers = this.store.select(activeCarriers);

  constructor(private readonly store: Store<AtcState>) {
  }

  ngOnInit(): void {
    this.store.dispatch(new GetActiveCarriers());
  }
}
