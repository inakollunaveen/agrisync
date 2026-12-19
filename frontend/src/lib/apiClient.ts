import type { AxiosInstance } from 'axios';
import {
  API_BASE_URL as RAW_API_BASE_URL,
  apiClient as rawApiClient,
  applyFieldErrors as rawApplyFieldErrors,
  extractApiError as rawExtractApiError,
  getAuthToken as rawGetAuthToken,
  hasMixedContentRisk as rawHasMixedContentRisk,
  registerUnauthorizedHandler as rawRegisterUnauthorizedHandler,
  setAuthToken as rawSetAuthToken,
} from '../api/client.js';

export const API_BASE_URL: string = RAW_API_BASE_URL;
export const apiClient: AxiosInstance = rawApiClient;

export function setAuthToken(token: string | null): void {
  rawSetAuthToken(token);
}

export function getAuthToken(): string | null {
  return rawGetAuthToken();
}

export function registerUnauthorizedHandler(handler: () => void): void {
  rawRegisterUnauthorizedHandler(handler);
}

export function hasMixedContentRisk(baseUrl?: string): boolean {
  return rawHasMixedContentRisk(baseUrl);
}

export interface ExtractedApiError {
  message: string;
  fieldErrors?: Record<string, string>;
  networkError: boolean;
  status?: number;
}

export function extractApiError(err: unknown): ExtractedApiError {
  return rawExtractApiError(err) as ExtractedApiError;
}

export function applyFieldErrors(
  fieldErrors: Record<string, string> | undefined,
  setError: (name: string, error: { type: string; message: string }) => void
): void {
  rawApplyFieldErrors(fieldErrors, setError);
}
