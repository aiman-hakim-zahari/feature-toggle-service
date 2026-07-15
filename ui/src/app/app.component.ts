import { Component, OnInit, signal } from '@angular/core';
import { FeatureFlagService } from './services/feature-flag.service';
import { FeatureFlag } from './models/feature-flag.model';
import { FlagFormDialogComponent, FlagFormSaveEvent } from './components/flag-form-dialog/flag-form-dialog.component';
import { EvaluateDialogComponent } from './components/evaluate-dialog/evaluate-dialog.component';

@Component({
  selector: 'app-root',
  imports: [FlagFormDialogComponent, EvaluateDialogComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  readonly flags = signal<FeatureFlag[]>([]);
  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);

  formOpen = false;
  formMode: 'create' | 'edit' = 'create';
  flagBeingEdited: FeatureFlag | null = null;
  formErrorMessage: string | null = null;
  saving = false;

  evaluatingFlagKey: string | null = null;
  pendingDeleteKey: string | null = null;
  togglingKey: string | null = null;
  deletingKey: string | null = null;

  constructor(private readonly featureFlagService: FeatureFlagService) {}

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.loading.set(true);
    this.errorMessage.set(null);
    this.featureFlagService.list().subscribe({
      next: (page) => {
        this.flags.set(page.content);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Could not reach the feature flag API. Is the backend running on port 8080?');
        this.loading.set(false);
      }
    });
  }

  openCreate(): void {
    this.pendingDeleteKey = null;
    this.formMode = 'create';
    this.flagBeingEdited = null;
    this.formErrorMessage = null;
    this.formOpen = true;
  }

  openEdit(flag: FeatureFlag): void {
    this.pendingDeleteKey = null;
    this.formMode = 'edit';
    this.flagBeingEdited = flag;
    this.formErrorMessage = null;
    this.formOpen = true;
  }

  closeForm(): void {
    this.formOpen = false;
    this.flagBeingEdited = null;
    this.formErrorMessage = null;
    this.saving = false;
  }

  onFormSave(event: FlagFormSaveEvent): void {
    this.formErrorMessage = null;
    this.saving = true;
    const request$ =
      event.mode === 'create'
        ? this.featureFlagService.create(event.request)
        : this.featureFlagService.update(event.flagKey, event.request);

    request$.subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();
        this.refresh();
      },
      error: (err) => {
        this.saving = false;
        this.formErrorMessage = err?.error?.message ?? 'Save failed.';
      }
    });
  }

  toggle(flag: FeatureFlag): void {
    this.pendingDeleteKey = null;
    this.togglingKey = flag.flagKey;
    this.featureFlagService.toggle(flag.flagKey).subscribe({
      next: (updated) => {
        this.togglingKey = null;
        this.flags.update((current) => current.map((f) => (f.flagKey === updated.flagKey ? updated : f)));
      },
      error: () => {
        this.togglingKey = null;
        this.errorMessage.set(`Could not toggle ${flag.flagKey}.`);
      }
    });
  }

  requestDelete(flag: FeatureFlag): void {
    this.pendingDeleteKey = flag.flagKey;
  }

  cancelDelete(): void {
    this.pendingDeleteKey = null;
  }

  confirmDelete(flag: FeatureFlag): void {
    this.deletingKey = flag.flagKey;
    this.featureFlagService.delete(flag.flagKey).subscribe({
      next: () => {
        this.deletingKey = null;
        this.pendingDeleteKey = null;
        this.refresh();
      },
      error: () => {
        this.deletingKey = null;
        this.errorMessage.set(`Could not delete ${flag.flagKey}.`);
      }
    });
  }

  openEvaluate(flag: FeatureFlag): void {
    this.pendingDeleteKey = null;
    this.evaluatingFlagKey = flag.flagKey;
  }

  closeEvaluate(): void {
    this.evaluatingFlagKey = null;
  }
}
