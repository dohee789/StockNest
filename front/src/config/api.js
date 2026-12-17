export const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8090';

/**
 * JWT 토큰을 자동으로 포함하는 fetch wrapper.
 * 401 응답 시 refreshToken으로 갱신 시도 → 실패하면 로그아웃.
 */
export async function authFetch(url, options = {}) {
    const accessToken = sessionStorage.getItem('ACCESS_TOKEN');
    const headers = { ...options.headers };
    if (accessToken) {
        headers['Authorization'] = `Bearer ${accessToken}`;
    }

    let res = await fetch(url, { ...options, headers });

    // 401이면 토큰 갱신 시도
    if (res.status === 401) {
        const refreshed = await tryRefreshToken();
        if (refreshed) {
            headers['Authorization'] = `Bearer ${sessionStorage.getItem('ACCESS_TOKEN')}`;
            res = await fetch(url, { ...options, headers });
        }
    }

    return res;
}

async function tryRefreshToken() {
    const refreshToken = sessionStorage.getItem('REFRESH_TOKEN');
    if (!refreshToken) return false;

    try {
        const res = await fetch(`${API_BASE_URL}/auth/refresh`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken }),
        });
        if (res.ok) {
            const data = await res.json();
            sessionStorage.setItem('ACCESS_TOKEN', data.accessToken);
            sessionStorage.setItem('REFRESH_TOKEN', data.refreshToken);
            return true;
        }
    } catch { /* ignore */ }

    // 갱신 실패 → 토큰 제거
    sessionStorage.removeItem('ACCESS_TOKEN');
    sessionStorage.removeItem('REFRESH_TOKEN');
    sessionStorage.removeItem('USER');
    sessionStorage.removeItem('USER_NAME');
    window.location.href = '/';
    return false;
}
