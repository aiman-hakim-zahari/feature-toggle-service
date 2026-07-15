export interface FeatureFlag {
  id: number;
  flagKey: string;
  name: string;
  description: string | null;
  enabled: boolean;
  rolloutPercentage: number;
  createdAt: string;
  updatedAt: string;
}

export interface CreateFeatureFlagRequest {
  flagKey: string;
  name: string;
  description: string | null;
  enabled: boolean;
  rolloutPercentage: number;
}

export interface UpdateFeatureFlagRequest {
  name: string;
  description: string | null;
  enabled: boolean;
  rolloutPercentage: number;
}

export type EvaluationReason =
  | 'DISABLED'
  | 'ENABLED'
  | 'ROLLOUT_INCLUDED'
  | 'ROLLOUT_EXCLUDED';

export interface FlagEvaluationResponse {
  flagKey: string;
  enabled: boolean;
  reason: EvaluationReason;
}

export interface PagedResponse<T> {
  content: T[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}
