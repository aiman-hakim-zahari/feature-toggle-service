import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FeatureFlagService } from '../../services/feature-flag.service';
import { FlagEvaluationResponse } from '../../models/feature-flag.model';
import { DialogShellComponent } from '../dialog-shell/dialog-shell.component';

@Component({
  selector: 'app-evaluate-dialog',
  imports: [FormsModule, DialogShellComponent],
  templateUrl: './evaluate-dialog.component.html',
  styleUrl: './evaluate-dialog.component.css'
})
export class EvaluateDialogComponent {
  @Input({ required: true }) flagKey!: string;
  @Output() close = new EventEmitter<void>();

  userId = '';
  result: FlagEvaluationResponse | null = null;
  errorMessage: string | null = null;
  loading = false;

  constructor(private readonly featureFlagService: FeatureFlagService) {}

  evaluate(): void {
    this.loading = true;
    this.result = null;
    this.errorMessage = null;

    this.featureFlagService.evaluate(this.flagKey, this.userId.trim()).subscribe({
      next: (response) => {
        this.result = response;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message ?? 'Evaluation failed.';
        this.loading = false;
      }
    });
  }

  onClose(): void {
    this.close.emit();
  }
}
