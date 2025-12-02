import {HOST} from '../hosts';
import RestApiClient from "./rest-client";
import { AuthService } from '../auth-service';
const endpoint = {
    auth: '/auth'
};

function login(credentials, callback) {
    let request = new Request(HOST.auth_api + '/auth/login', {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(credentials)
    });

    RestApiClient.performRequest(request, callback);
}

function registerUser(user, callback) {
    let request = new Request(HOST.auth_api + '/auth/register', {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(user)
    });

    RestApiClient.performRequest(request, callback);
}

export {
    login,
    registerUser
};
export const registerUserByAdmin = async (user, role) => {
    // 💡 Notă: Trimiterea rolului ca query parameter: ?role=ADMIN
    const baseUrl = 'http://localhost';
    const response = await fetch(`${baseUrl}/auth/admin/register?role=${role}`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`, // 👈 NEVOIE DE TOKEN ADMIN
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(user)
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Eroare la înregistrare admin (status ${response.status}): ${errorText}`);
    }
    // 💡 MODIFICARE AICI: NU încercați să parsați JSON dacă răspunsul este 204 No Content (corp gol)
    if (response.status === 204 || response.headers.get('content-length') === '1') {
        return; // Returnează undefined. Succes fără date.
    }

    // Dacă există conținut, returnați JSON-ul
    return response.json();
};