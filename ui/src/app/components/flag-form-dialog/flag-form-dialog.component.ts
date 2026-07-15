import { Component, EventEmitter, inject, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CreateFeatureFlagRequest, FeatureFlag, UpdateFeatureFlagRequest } from '../../models/feature-flag.model';
import { DialogShellComponent } from '../dialog-shell/dialog-shell.component';

export type FlagFormSaveEvent =
  | { mode: 'create'; request: CreateFeatureFlagRequest }
  | { mode: 'edit'; flagKey: string; request: UpdateFeatureFlagRequest };

@Component({
  selector: 'app-flag-form-dialog',
  imports: [ReactiveFormsModule, DialogShellComponent],
  templateUrl: './flag-form-dialog.component.html',
  styleUrl: './flag-form-dialog.component.css'
})
export class FlagFormDialogComponent implements OnChanges {
  @Input() mode: 'create' | 'edit' = 'create';
  @Input() flag: FeatureFlag | null = null;
  @Input() errorMessage: string | null = null;
  @Input() saving = false;
  @Output() save = new EventEmitter<FlagFormSaveEvent>();
  @Output() cancel = new EventEmitter<void>();

  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.group({
    flagKey: ['', [Validators.required, Validators.maxLength(100)]],
    name: ['', [Validators.required, Validators.maxLength(150)]],
    description: ['', [Validators.maxLength(500)]],
    enabled: [false],
    rolloutPercentage: [100, [Validators.required, Validators.min(0), Validators.max(100)]]
  });

  get title(): string {
    return this.mode === 'create' ? 'New feature flag' : `Edit ${this.flag?.flagKey}`;
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['flag'] || changes['mode']) {
      if (this.mode === 'edit' && this.flag) {
        this.form.patchValue({
          flagKey: this.flag.flagKey,
          name: this.flag.name,
          description: this.flag.description ?? '',
          enabled: this.flag.enabled,
          rolloutPercentage: this.flag.rolloutPercentage
        });
        this.form.controls.flagKey.disable();
      } else {
        this.form.reset({ flagKey: '', name: '', description: '', enabled: false, rolloutPercentage: 100 });
        this.form.controls.flagKey.enable();
      }
    }
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const description = value.description?.trim() ? value.description.trim() : null;

    if (this.mode === 'create') {
      this.save.emit({
        mode: 'create',
        request: {
          flagKey: value.flagKey!.trim(),
          name: value.name!.trim(),
          description,
          enabled: value.enabled!,
          rolloutPercentage: value.rolloutPercentage!
        }
      });
    } else {
      this.save.emit({
        mode: 'edit',
        flagKey: this.flag!.flagKey,
        request: {
          name: value.name!.trim(),
          description,
          enabled: value.enabled!,
          rolloutPercentage: value.rolloutPercentage!
        }
      });
    }
  }

  onCancel(): void {
    this.cancel.emit();
  }
}
