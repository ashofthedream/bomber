import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { Carrier } from '../../models/carrier';

@Component({
  standalone: false,
  selector: 'atc-carrier-label',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './carrier-label.component.html'
})
export class CarrierLabelComponent {

  @Input()
  carrier!: Carrier;

}
