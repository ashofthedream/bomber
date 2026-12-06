import { TestGroup } from '../../core/models/test-group';
import { TestSuite } from '../../core/models/test-suite';

export interface Carrier {
  id: string;
  uri: string;
  apps: TestGroup[];
  suites: TestSuite[];
}
