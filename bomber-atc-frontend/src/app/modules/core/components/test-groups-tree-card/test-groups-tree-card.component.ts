import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { NzTreeNodeOptions } from 'ng-zorro-antd/tree';
import { Store } from '@ngrx/store';
import { activeCarriersLoading } from '../../../carrier/store/carrier.selectors';
import { AddToFlight } from '../../../flight/store/flight.actions';
import { AtcState } from '../../../shared/store/atc.state';
import { applications } from '../../store/app.selectors';
import { AppTreeNode, NodeType } from '../../store/app.state';


@Component({
  standalone: false,
  selector: 'atc-app-active',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './test-groups-tree-card.component.html'
})
export class TestGroupTreeCardComponent {
  selected: AppTreeNode | null = null;

  activeCarriersLoading = this.store.select(activeCarriersLoading);
  testGroups = this.store.select(applications);

  @Input()
  editable = false;

  constructor(private readonly store: Store<AtcState>) {
  }

  select(nodeOptions: NzTreeNodeOptions | null | undefined) {
    if (!nodeOptions) {
      return;
    }
    const node = nodeOptions as AppTreeNode;
    this.selected = this.selected?.key !== node.key ? node : null;
  }

  add(nodeOptions: NzTreeNodeOptions) {
    const node = nodeOptions as AppTreeNode;
    if (node.type === NodeType.TEST_APP) {
      node.children.forEach(testSuite => this.add(testSuite));
      return;
    }

    if (node.type === NodeType.TEST_SUITE) {
      node.children.forEach(testCase => this.add(testCase));
      return;
    }

    this.store.dispatch(new AddToFlight(node));
  }
}
