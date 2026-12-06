import { TestApp } from '../../core/models/test-app';

export interface TestFlight {
  id?: number;
  testApps: TestApp[];
}
