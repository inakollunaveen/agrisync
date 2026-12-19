import axios from 'axios';

export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

/** @type {string | null} */
let inMemoryToken = null;
/** @type {(() => void) | null} */
let onUnauthorizedHandler = null;

/**
 * Set or clear the in-memory JWT bearer token (never stored in localStorage/sessionStorage).
 * @param {string | null} token
 */
export function setAuthToken(token) {
  inMemoryToken = token;
}

/** @returns {string | null} */
export function getAuthToken() {
  return inMemoryToken;
}

/**
 * Register a callback invoked when the backend returns HTTP 401 for an authenticated request.
 * @param {() => void} handler
 */
export function registerUnauthorizedHandler(handler) {
  onUnauthorizedHandler = handler;
}

/**
 * Detects mixed-content risk: HTTPS page calling a non-localhost HTTP API URL.
 * @param {string} [baseUrl]
 * @returns {boolean}
 */
export function hasMixedContentRisk(baseUrl = API_BASE_URL) {
  if (typeof window === 'undefined') return false;
  if (window.location.protocol !== 'https:') return false;
  try {
    const parsed = new URL(baseUrl, window.location.origin);
    const isLocal =
      parsed.hostname === 'localhost' ||
      parsed.hostname === '127.0.0.1' ||
      parsed.hostname === '::1';
    return parsed.protocol === 'http:' && !isLocal;
  } catch {
    return false;
  }
}

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  if (inMemoryToken) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${inMemoryToken}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error?.response?.status === 401 && inMemoryToken) {
      inMemoryToken = null;
      if (onUnauthorizedHandler) {
        onUnauthorizedHandler();
      }
      if (typeof window !== 'undefined' && window.location.pathname !== '/login') {
        window.history.pushState({}, '', '/login');
        window.dispatchEvent(new PopStateEvent('popstate'));
      }
    }
    return Promise.reject(error);
  }
);

/**
 * Map backend API errors (including validation fieldErrors) into a normalized shape for forms and banners.
 * @param {unknown} err
 * @returns {{ message: string, fieldErrors?: Record<string, string>, networkError: boolean, status?: number }}
 */
export function extractApiError(err) {
  if (axios.isAxiosError(err)) {
    if (!err.response) {
      return {
        message: `Backend not connected (URL: ${API_BASE_URL}). Start the Spring Boot server and verify VITE_API_BASE_URL.`,
        networkError: true,
      };
    }
    const payload = err.response.data;
    if (payload && typeof payload === 'object' && 'message' in payload) {
      return {
        message: String(payload.message || 'Request failed.'),
        fieldErrors: payload.fieldErrors,
        networkError: false,
        status: err.response.status,
      };
    }
    return {
      message: `Request failed with status ${err.response.status}.`,
      networkError: false,
      status: err.response.status,
    };
  }
  return {
    message: err instanceof Error ? err.message : 'An unexpected error occurred.',
    networkError: false,
  };
}

/**
 * Apply backend fieldErrors directly onto a react-hook-form setError function.
 * @param {Record<string, string> | undefined} fieldErrors
 * @param {(name: string, error: { type: string, message: string }) => void} setError
 */
export function applyFieldErrors(fieldErrors, setError) {
  if (!fieldErrors || typeof setError !== 'function') return;
  for (const [field, message] of Object.entries(fieldErrors)) {
    setError(field, { type: 'server', message });
  }
}

export default apiClient;
