/**
 * ScholarSpot Authentication Service
 * Manages JWT tokens and user sessions
 */
const AuthService = {
    setToken(token) { localStorage.setItem('scholarspot_token', token); },
    getToken() { return localStorage.getItem('scholarspot_token'); },
    setUser(user) { localStorage.setItem('scholarspot_user', JSON.stringify(user)); },
    getUser() {
        try { return JSON.parse(localStorage.getItem('scholarspot_user')); }
        catch { return null; }
    },
    isAuthenticated() { return !!this.getToken(); },
    logout() {
        localStorage.removeItem('scholarspot_token');
        localStorage.removeItem('scholarspot_user');
        window.location.href = 'login.html';
    },
    requireAuth(role) {
        if (!this.isAuthenticated()) {
            window.location.href = role === 'ADMIN' ? 'admin-login.html' : 'login.html';
            return false;
        }
        if (role) {
            const user = this.getUser();
            if (!user || user.role !== role) {
                window.location.href = role === 'ADMIN' ? 'admin-login.html' : 'login.html';
                return false;
            }
        }
        return true;
    }
};
