import { NzTreeNodeOptions } from 'ng-zorro-antd/tree';

export interface CoreState {

}


export enum NodeType {
  TEST_GROUP = 'TEST_GROUP',
  TEST_SUITE = 'TEST_SUITE',
  TEST_CASE = 'TEST_CASE'
}

export interface TestGroupTreeNode extends NzTreeNodeOptions {
  type: NodeType;
  testApp: string;
  testSuite: string;
  testCase: string;
  children: TestGroupTreeNode[];
  carriers: string[];
}

export const initialCoreState: CoreState = {

};
