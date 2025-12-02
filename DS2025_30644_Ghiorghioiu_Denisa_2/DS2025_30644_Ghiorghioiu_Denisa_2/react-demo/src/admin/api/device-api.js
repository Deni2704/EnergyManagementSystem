// src/admin/api/device-api.js
import { AuthService } from '../../commons/auth-service';

const API_ADMIN_URL = 'http://localhost/device';

const handleResponse = async (response) => {
    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Eroare la fetch (${response.status}): ${errorText}`);
    }
    return response.json();
};

export const getAllDevices = async () => {
    const response = await fetch(`${API_ADMIN_URL}`, {
        method: 'GET',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
    });
    return handleResponse(response);
};

export const getDevicesByUser = async (userId) => {
    const response = await fetch(`${API_ADMIN_URL}/user/${userId}`, {
        method: 'GET',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
    });
    return handleResponse(response);
};

export const createDevice = async (deviceData) => {
    const response = await fetch(`${API_ADMIN_URL}`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(deviceData),
    });
    if (!response.ok) throw new Error(`Eroare la creare device (${response.status})`);
    return response;
};

export const updateDevice = async (id, deviceData) => {
    const response = await fetch(`${API_ADMIN_URL}/${id}`, {
        method: 'PUT',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(deviceData),
    });
    return handleResponse(response);
};

export const patchDevice = async (id, deviceData) => {
    const response = await fetch(`${API_ADMIN_URL}/${id}`, {
        method: 'PATCH',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(deviceData),
    });
    return handleResponse(response);
};

export const deleteDevice = async (id) => {
    const response = await fetch(`${API_ADMIN_URL}/${id}`, {
        method: 'DELETE',
        headers: {
            'Authorization': `Bearer ${AuthService.getToken()}`,
        },
    });
    if (!response.ok) throw new Error(`Eroare la ștergere device (${response.status})`);
    return true;
};
