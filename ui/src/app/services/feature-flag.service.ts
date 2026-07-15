import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CreateFeatureFlagRequest,
  FeatureFlag,
  FlagEvaluationResponse,
  PagedResponse,
  UpdateFeatureFlagRequest
} from '../models/feature-flag.model';

@Injectable({ providedIn: 'root' })
export class FeatureFlagService {
  private readonly baseUrl = `${environment.apiBaseUrl}/api/flags`;

  constructor(private readonly http: HttpClient) {}

  list(): Observable<PagedResponse<FeatureFlag>> {
    return this.http.get<PagedResponse<FeatureFlag>>(this.baseUrl, {
      params: new HttpParams().set('size', 100)
    });
  }

  create(request: CreateFeatureFlagRequest): Observable<FeatureFlag> {
    return this.http.post<FeatureFlag>(this.baseUrl, request);
  }

  update(flagKey: string, request: UpdateFeatureFlagRequest): Observable<FeatureFlag> {
    return this.http.put<FeatureFlag>(`${this.baseUrl}/${flagKey}`, request);
  }

  delete(flagKey: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${flagKey}`);
  }

  toggle(flagKey: string): Observable<FeatureFlag> {
    return this.http.patch<FeatureFlag>(`${this.baseUrl}/${flagKey}/toggle`, {});
  }

  evaluate(flagKey: string, userId: string): Observable<FlagEvaluationResponse> {
    let params = new HttpParams();
    if (userId) {
      params = params.set('userId', userId);
    }
    return this.http.get<FlagEvaluationResponse>(`${this.baseUrl}/${flagKey}/evaluate`, { params });
  }
}
