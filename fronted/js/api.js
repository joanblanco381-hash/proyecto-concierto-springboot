const API_BASE_URL = (window.location.protocol === 'http:' || window.location.protocol === 'https:') && window.location.port === '8080'
    ? ''
    : 'http://localhost:8080';

const AUTH_TOKEN_KEY = 'cc_auth_token';
const AUTH_USER_KEY = 'cc_auth_user';

const getAuthToken = () => localStorage.getItem(AUTH_TOKEN_KEY);

const getAuthUser = () => {
    try {
        const raw = localStorage.getItem(AUTH_USER_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch {
        return null;
    }
};

const setAuthSession = (authResponse) => {
    if (authResponse && authResponse.token) {
        localStorage.setItem(AUTH_TOKEN_KEY, authResponse.token);
    }
    if (authResponse && authResponse.usuario) {
        localStorage.setItem(AUTH_USER_KEY, JSON.stringify(authResponse.usuario));
    }
};

const clearAuthSession = () => {
    localStorage.removeItem(AUTH_TOKEN_KEY);
    localStorage.removeItem(AUTH_USER_KEY);
};

const extractApiError = (data, status) => {
    if (data && data.errores && typeof data.errores === 'object') {
        const detalles = Object.entries(data.errores)
            .map(([campo, mensaje]) => `${campo}: ${mensaje}`)
            .join('\n');
        if (detalles) {
            return detalles;
        }
    }
    if (data && data.detail) {
        return data.detail;
    }
    if (data && data.title) {
        return data.title;
    }
    return `Error HTTP ${status}`;
};

const apiRequest = async (path, options = {}) => {
    const {
        method = 'GET',
        body,
        headers = {},
        auth = true
    } = options;

    const requestHeaders = {
        Accept: 'application/json',
        ...headers
    };

    if (body !== undefined && !requestHeaders['Content-Type']) {
        requestHeaders['Content-Type'] = 'application/json';
    }

    const token = auth ? getAuthToken() : null;
    if (token) {
        requestHeaders.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        method,
        headers: requestHeaders,
        body: body !== undefined ? JSON.stringify(body) : undefined
    });

    if (response.status === 204) {
        return null;
    }

    const rawText = await response.text();
    let data = null;
    if (rawText) {
        try {
            data = JSON.parse(rawText);
        } catch {
            data = null;
        }
    }

    if (!response.ok) {
        const error = new Error(extractApiError(data, response.status));
        error.status = response.status;
        error.data = data;
        throw error;
    }

    return data;
};
