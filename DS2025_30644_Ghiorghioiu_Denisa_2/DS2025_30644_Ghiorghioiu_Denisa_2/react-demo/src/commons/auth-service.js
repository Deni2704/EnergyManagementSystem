const TOKEN_KEY = 'jwt_token';
const ROLE_KEY = 'user_role';
const parseJwt = (token) => {
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
            return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
        }).join(''));
        return JSON.parse(jsonPayload);
    } catch (e) {
        return null;
    }
};
export const AuthService = {
    setAuthData: (token, role) => {
        localStorage.setItem(TOKEN_KEY, token);
        localStorage.setItem(ROLE_KEY, role);
    },

    isAuthenticated: () => {
        return !!localStorage.getItem(TOKEN_KEY);
    },

    getToken: () => {
        return localStorage.getItem(TOKEN_KEY);
    },

    getRole: () => {
        return localStorage.getItem(ROLE_KEY);
    },

    isAdmin: () => {
        return AuthService.isAuthenticated() && AuthService.getRole() === 'ADMIN';

    },

    isUser: () => {

        return AuthService.isAuthenticated() && AuthService.getRole() === 'USER';
    },

    // 7. Logout
    logout: () => {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(ROLE_KEY);
        // Redirecționare
        window.location.href = '/';
    },
    getUserId: () => {
        const token = localStorage.getItem(TOKEN_KEY);
        if (!token) {
            return null;
        }

        const decodedToken = parseJwt(token);

        if (decodedToken) {

            return decodedToken.sub || decodedToken.userId || null;
        }

        return null;
    },

    getUserName: () => {
        const token = localStorage.getItem(TOKEN_KEY);
        if (!token) {
            return 'Oaspete';
        }
        const decodedToken = parseJwt(token);
        return decodedToken.name || decodedToken.username || 'Utilizator';
    },
};