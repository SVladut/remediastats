type ErrorBody = { code?: string; message?: string; fields?: Record<string, unknown> };

export class ApiError extends Error {
  constructor(public status: number, public details: ErrorBody) {
    super(details.message || 'Cererea nu a putut fi finalizată.');
  }
}

type Csrf = { token: string; headerName: string };
let csrf: Promise<Csrf> | undefined;
export function resetCsrf() { csrf = undefined; }

async function responseError(response: Response) {
  const details = await response.json().catch(() => ({})) as ErrorBody;
  return new ApiError(response.status,details);
}

function token() {
  csrf ??= fetch('/api/v1/auth/csrf',{ cache: 'no-store', credentials: 'same-origin' }).then(async response => {
    if (!response.ok) throw await responseError(response);
    return response.json() as Promise<Csrf>;
  }).catch(error => { resetCsrf(); throw error; });
  return csrf;
}

export async function api<T = void>(path: string, method = 'GET', body?: unknown, retry = true): Promise<T> {
  const headers = new Headers({ Accept: 'application/json' });
  if (method !== 'GET') {
    const { headerName, token: value } = await token();
    headers.set(headerName,value);
    if (body !== undefined && !(body instanceof FormData)) headers.set('Content-Type','application/json');
  }
  const response = await fetch('/api/v1' + path,{
    method,headers, credentials: 'same-origin', cache: 'no-store',
    body: body === undefined ? undefined : body instanceof FormData ? body : JSON.stringify(body),
    keepalive: path === '/analytics/events',
  });
  if (!response.ok) {
    const error = await responseError(response);
    if (retry && method !== 'GET' && error.status === 403 && error.details.code === 'forbidden') {
      resetCsrf();
      return api<T>(path,method,body,false);
    }
    throw error;
  }
  if (response.status === 204 || !response.headers.get('Content-Type')?.includes('json')) return undefined as T;
  return response.json() as Promise<T>;
}
