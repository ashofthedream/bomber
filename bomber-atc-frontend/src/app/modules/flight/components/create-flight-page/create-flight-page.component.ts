import { Component, OnInit, ChangeDetectionStrategy, TemplateRef } from '@angular/core';
import { Store } from '@ngrx/store';
import { NzModalService } from 'ng-zorro-antd/modal';
import { GetActiveCarriers } from '../../../carrier/store/carrier.actions';
import { activeCarriers } from '../../../carrier/store/carrier.selectors';
import { AtcState } from '../../../shared/store/atc.state';
import { CancelCreatedFlight, MoveCaseInPlan, ApplyFlightPlanConfigToAll, ResetFlightPlanSettings, RemoveFromFlight, StartCreatedFlight, TestCaseSettings, ToggleCarrier, UpdateFlightPlanTestCaseConfig, UpdateGlobalFlightPlanTestCaseConfig } from '../../store/flight.actions';
import { createdFlightPlanApps, createdFlightPlanGlobalConfiguration, flightCanNotBeStarted } from '../../store/flight.selectors';
import { DEFAULT_GLOBAL_TEST_CASE_SETTINGS } from '../../store/flight.state';

@Component({
  standalone: false,
  selector: 'atc-flight-create',
  changeDetection: ChangeDetectionStrategy.Eager,
  templateUrl: './create-flight-page.component.html'
})
export class CreateFlightPageComponent implements OnInit {

  readonly defaultSettings: TestCaseSettings = DEFAULT_GLOBAL_TEST_CASE_SETTINGS;

  testApps = this.store.select(createdFlightPlanApps);
  carriers = this.store.select(activeCarriers);
  flightCanNotBeStarted = this.store.select(flightCanNotBeStarted);
  globalConfig = this.store.select(createdFlightPlanGlobalConfiguration);

  dragFrom: { app: string; suite: string; idx: number } | null = null;
  dragOverIdx: number | null = null;

  settingsApp = '';
  settingsSuite = '';
  settingsCase = '';
  settingsThreads = '1';
  settingsDurationSeconds = '10';
  settingsIterations = '25';
  globalMode = false;

  settingsForm: TemplateRef<any> | null = null;

  constructor(private readonly store: Store<AtcState>, private readonly modal: NzModalService) {
  }

  ngOnInit(): void {
    this.store.dispatch(new GetActiveCarriers());
  }

  startFlight() {
    this.store.dispatch(new StartCreatedFlight());
  }

  cancelFlight() {
    this.store.dispatch(new ResetFlightPlanSettings());
    this.store.dispatch(new CancelCreatedFlight());
  }

  dragStart(app: string, suite: string, idx: number): void {
    this.dragFrom = {app, suite, idx};
  }

  dragOver(event: DragEvent, idx: number): void {
    event.preventDefault();
    this.dragOverIdx = idx;
  }

  dragLeave(): void {
    this.dragOverIdx = null;
  }

  drop(event: DragEvent, app: string, suite: string, idx: number): void {
    event.preventDefault();
    const from = this.dragFrom;
    this.dragFrom = null;
    this.dragOverIdx = null;
    if (from && (from.app !== app || from.suite !== suite || from.idx !== idx)) {
      this.store.dispatch(new MoveCaseInPlan(from.app, from.suite, from.idx, idx));
    }
  }

  removeFromFlight(testAppName: string, testSuiteName: string, testCaseName: string) {
    this.store.dispatch(new RemoveFromFlight({testApp: testAppName, testSuite: testSuiteName, testCase: testCaseName}));
  }

  openSettings(content: TemplateRef<any>, testAppName: string, testSuiteName: string, testCaseName: string, configuration: TestCaseSettings | null) {
    this.globalMode = false;
    this.openDialog(content, configuration ?? this.defaultSettings, 'Settings: ' + testAppName + ' / ' + testSuiteName + ' / ' + testCaseName);
    this.settingsApp = testAppName;
    this.settingsSuite = testSuiteName;
    this.settingsCase = testCaseName;
  }

  openGlobalSettings(content: TemplateRef<any>, configuration: TestCaseSettings | null) {
    this.globalMode = true;
    this.openDialog(content, configuration ?? this.defaultSettings, 'Global settings (applies to cases without own settings)');
  }

  private openDialog(content: TemplateRef<any>, configuration: TestCaseSettings, title: string) {
    this.settingsThreads = String(configuration.settings.threads);
    this.settingsDurationSeconds = String(configuration.settings.duration ?? (configuration.settings as any).time ?? this.defaultSettings.settings.duration);
    this.settingsIterations = String(configuration.settings.iterations);
    this.settingsForm = content;
    this.modal.create({nzTitle: title, nzContent: content, nzClosable: true, nzFooter: null});
  }

  isDefaultThreads(): boolean {
    return Number(this.settingsThreads) === this.defaultSettings.settings.threads;
  }

  isDefaultDurationSeconds(): boolean {
    return Number(this.settingsDurationSeconds) === this.defaultSettings.settings.duration;
  }

  isDefaultIterations(): boolean {
    return Number(this.settingsIterations) === this.defaultSettings.settings.iterations;
  }

  settingsDiffers(): boolean {
    return !this.isDefaultThreads() || !this.isDefaultDurationSeconds() || !this.isDefaultIterations();
  }

  configurationDiffers(configuration: TestCaseSettings | null | undefined): boolean {
    const base = this.defaultSettings.settings;
    if (!configuration || !configuration.settings) {
      return false;
    }
    return configuration.settings.threads !== base.threads
        || configuration.settings.duration !== base.duration
        || configuration.settings.iterations !== base.iterations;
  }

  saveSettings() {
    const configuration: TestCaseSettings = {
      settings: {
        threads: Number(this.settingsThreads) || this.defaultSettings.settings.threads,
        duration: Number(this.settingsDurationSeconds) || this.defaultSettings.settings.duration,
        iterations: Number(this.settingsIterations) || this.defaultSettings.settings.iterations
      }
    };
    if (this.globalMode) {
      this.store.dispatch(new UpdateGlobalFlightPlanTestCaseConfig(configuration));
    } else {
      this.store.dispatch(new UpdateFlightPlanTestCaseConfig(this.settingsApp, this.settingsSuite, this.settingsCase, configuration));
    }
    this.modal.closeAll();
  }

  saveSettingsForAll() {
    const configuration: TestCaseSettings = {
      settings: {
        threads: Number(this.settingsThreads) || this.defaultSettings.settings.threads,
        duration: Number(this.settingsDurationSeconds) || this.defaultSettings.settings.duration,
        iterations: Number(this.settingsIterations) || this.defaultSettings.settings.iterations
      }
    };
    this.store.dispatch(new UpdateGlobalFlightPlanTestCaseConfig(configuration));
    this.store.dispatch(new ApplyFlightPlanConfigToAll(configuration));
    this.modal.closeAll();
  }

  toggleCarrier(carrier: string) {
    this.store.dispatch(new ToggleCarrier(carrier));
  }
}
