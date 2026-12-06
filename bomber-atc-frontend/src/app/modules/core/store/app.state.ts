import { NzTreeNodeOptions } from 'ng-zorro-antd/tree';

export enum NodeType {
  TEST_APP = 'TEST_APP',
  TEST_SUITE = 'TEST_SUITE',
  TEST_CASE = 'TEST_CASE'
}

export interface AppTreeNode extends NzTreeNodeOptions {
  type: NodeType;
  testApp: string;
  testSuite: string | null;
  testCase: string | null;
  children: AppTreeNode[];
  carriers: string[];
}

export interface AppState {

}

export const initialAppState: AppState = {

};
