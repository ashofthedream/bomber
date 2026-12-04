import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { Settings } from '../../models/settings';

@Component({
  standalone: false,
  selector: 'atc-settings-label',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './settings-label.component.html'
})
export class SettingsLabelComponent {

  @Input()
  settings!: Settings;
}
