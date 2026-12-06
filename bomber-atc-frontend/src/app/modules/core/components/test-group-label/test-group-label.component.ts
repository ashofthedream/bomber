import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { TestGroup } from '../../models/test-group';

@Component({
  standalone: false,
  selector: 'atc-test-group-label',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './test-group-label.component.html'
})
export class TestGroupLabelComponent {

  @Input()
  group!: TestGroup;

}
