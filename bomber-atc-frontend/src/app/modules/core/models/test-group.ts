import { TestSuite } from './test-suite';

export interface TestGroup {
  name: string;
  testSuites: TestSuite[];
}
