import { Configuration } from './configuration';

export interface TestCase {
  name: string;
  configuration: Configuration | null;
}
