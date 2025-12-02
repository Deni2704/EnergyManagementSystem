// src/admin/api/user-api.js
import { AuthService } from '../../commons/auth-service';
import RestClient from "../../commons/api/rest-client";
import { HOST } from '../../commons/hosts';
const API_ADMIN_URL = 'http://localhost'; // Traefik rulează pe port 80
const DEVICE_API_PATH = '/device';
export const getAllUsers = async () => {
    const response = await fetch(`${API_ADMIN_URL}/people`, {
        method: 'GET',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
    });

    if (!response.ok) {
        throw new Error('Eroare la fetch: ' + response.status);
    }

    return response.json();
};

export const getDevicesForUser = async (userId) => {
    const url = `${API_ADMIN_URL}${DEVICE_API_PATH}/user/${userId}`;

    console.log("Request URL: " + url);
    console.log("id user: " + userId);

    const response = await fetch(url, {
        method: 'GET',
        headers: {
            // Use AuthService.getToken() for consistency
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
    });

    if (!response.ok) {
        throw new Error(`Eroare la fetch-ul dispozitivelor (status ${response.status})`);
    }

    // Return the JSON data (the list of devices)
    return response.json();
};
export const deleteUser = async (id) => {
    const response = await fetch(`${API_ADMIN_URL}/people/${id}`, {
        method: 'DELETE',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
        },
    });

    if (!response.ok) throw new Error(`Eroare la ștergere (status ${response.status})`);
};

export const updateUser = async (id, userData) => {
    const payload = {
        name: userData.name,
        age: parseInt(userData.age),
        address: userData.address || "N/A" // adaugă un fallback
    };

    const response = await fetch(`http://localhost/people/${id}`, {
        method: 'PUT',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const errText = await response.text();
        throw new Error(`Eroare la update (${response.status}): ${errText}`);
    }

    return response.json();
};
