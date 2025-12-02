// src/admin/components/DeviceList.js
import React, { useEffect, useState } from 'react';
import {Table, Spinner, Button, Alert} from 'reactstrap';
import * as API_DEVICE from '../api/device-api';
import APIResponseErrorMessage from '../../commons/errorhandling/api-response-error-message';

const DeviceList = () => {
    const [devices, setDevices] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchDevices();
    }, []);

    const fetchDevices = async () => {
        setLoading(true);
        setError(null);
        try {
            const result = await API_DEVICE.getAllDevices();
            setDevices(result);
        } catch (err) {
            setError(err);
        } finally {
            setLoading(false);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Ești sigur că vrei să ștergi acest dispozitiv?')) return;
        try {
            await API_DEVICE.deleteDevice(id);
            setDevices(devices.filter(d => d.id !== id));
        } catch (err) {
            alert('Eroare la ștergere: ' + err.message);
        }
    };

    const handleEdit = async (device) => {
        const newName = prompt('Noul nume al dispozitivului:', device.name);
        if (newName === null || newName.trim() === '') return;

        const updatedDevice = { ...device, name: newName };

        try {
            await API_DEVICE.updateDevice(device.id, updatedDevice);
            setDevices(devices.map(d => (d.id === device.id ? updatedDevice : d)));
        } catch (err) {
            alert('Eroare la actualizare: ' + err.message);
        }
    };


    if (loading) {
        return (
            <div className="text-center mt-4">
                <Alert color="info">Se încarcă lista de devices...</Alert>
            </div>
        );
    }
    if (error)
        return <APIResponseErrorMessage error={error} errorStatus={error.status} />;

    return (
        <div>
            <h3>Management Dispozitive</h3>

            <Table striped responsive className="mt-3">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Nume</th>
                    <th>Descriere</th>
                    <th>Consum Maxim (kWh)</th>
                    <th>Acțiuni</th>
                </tr>
                </thead>
                <tbody>
                {devices.length === 0 ? (
                    <tr>
                        <td colSpan="5" className="text-center">
                            Nu există dispozitive înregistrate.
                        </td>
                    </tr>
                ) : (
                    devices.map((device) => (
                        <tr key={device.id}>
                            <td>{device.id}</td>
                            <td>{device.name}</td>
                            <td>{device.description}</td>
                            <td>{device.maxConsumption}</td>
                            <td>
                                <Button
                                    color="warning"
                                    size="sm"
                                    className="me-2"
                                    onClick={() => handleEdit(device)}
                                >
                                    Editează
                                </Button>
                                <Button
                                    color="danger"
                                    size="sm"
                                    onClick={() => handleDelete(device.id)}
                                >
                                    Șterge
                                </Button>
                            </td>
                        </tr>
                    ))
                )}
                </tbody>
            </Table>
        </div>
    );
};

export default DeviceList;
