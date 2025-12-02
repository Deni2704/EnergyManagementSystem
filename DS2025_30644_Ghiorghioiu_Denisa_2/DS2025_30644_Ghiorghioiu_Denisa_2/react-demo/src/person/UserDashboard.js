// src/person/UserDashboard.js (Cod actualizat)

import React, { useEffect, useState } from 'react';
import {Container, Row, Col, Card, CardBody, CardTitle, Alert, Button, Input, FormGroup, Label} from 'reactstrap';
import { AuthService } from '../commons/auth-service';
import { getDevicesForUser } from '../admin/api/user-api';
import EnergyHistoryChart from './components/EnergyHistoryChart';
import './UserDashboard.css';

const UserDashboard = () => {
    const [devices, setDevices] = useState([]);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);
    const [selectedDeviceId, setSelectedDeviceId] = useState(null);

    const [userName] = useState(AuthService.getUserName());
    const userId = AuthService.getUserId();

    useEffect(() => {
        if (userId) {
            // Apel direct
            fetchUserDevices(userId);
        } else {
            setError(new Error("ID-ul utilizatorului nu a putut fi găsit."));
            setLoading(false);
        }
    }, [userId]);

    const fetchUserDevices = async (id) => {
        setLoading(true);
        setError(null);

        try {
            // Așteaptă Promise-ul returnat de functia API
            const devicesList = await getDevicesForUser(id);

            console.log("Date primite de la server (frontend):", devicesList);

            setDevices(devicesList);

        } catch (err) {
            console.error("Eroare la preluarea dispozitivelor:", err.message);
            setError(new Error(`Eroare la încărcare: ${err.message}`));

        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="user-dashboard">
        <Container className="mt-4">
            <Row>
                <Col>
                    <div className="dashboard-header">
                        <h1>Bine ai venit, {userName}!</h1>
                        <p className="lead">Aceasta este zona ta personală de monitorizare a energiei.</p>
                    </div>
                </Col>
            </Row>

            {loading && <p>Se încarcă dispozitivele...</p>}
            {error && <Alert color="danger">Eroare la încărcarea datelor: **{error.message}**</Alert>}

            <Row className="mt-4">
                <Col md="12">
                    <h3 className="section-title">Dispozitivele Tale ({devices.length})</h3>
                </Col>
                {devices.length === 0 && !loading && !error && (
                    <Col md="12"><p className="text-info">Nu ai dispozitive alocate în prezent.</p></Col>
                )}
                {devices.map(device => (
                    <Col md="6" lg="4" key={device.id} className="mb-4">
                        <Card className="device-card h-100">
                            <CardBody>
                                <div className="device-info">
                                    <CardTitle tag="h5">
                                        {device.name || device.description || 'Dispozitiv Fără Nume'}
                                    </CardTitle>
                                    <p><strong>Descriere:</strong> {device.description}</p>
                                    <p className="text-muted">
                                        <strong>Consum Maxim Permis:</strong> {device.maxConsumption} kWh
                                    </p>
                                </div>
                                
                                <div className="device-actions">
                                    <Button
                                        className="btn-view-history w-100"
                                        size="sm"
                                        onClick={() => setSelectedDeviceId(device.id)}
                                    >
                                        📈 Vezi Istoric Consum
                                    </Button>
                                </div>
                            </CardBody>
                        </Card>
                    </Col>
                ))}
            </Row>

            {/* Grafic Istoric Consum */}
            {selectedDeviceId && (
                <Row className="mt-4">
                    <Col md="12">
                        <div className="device-selector-section">
                            <FormGroup>
                                <Label for="deviceSelect">🔌 Dispozitiv Selectat:</Label>
                                <Input
                                    pt="0"
                                    pb={"0"}
                                    type="select"
                                    id="deviceSelect"
                                    value={selectedDeviceId}
                                    onChange={(e) => setSelectedDeviceId(e.target.value)}
                                >
                                    <option value="">-- Selectează un dispozitiv --</option>
                                    {devices.map(device => (
                                        <option key={device.id} value={device.id}>
                                            {device.name || device.description}
                                        </option>
                                    ))}
                                </Input>
                            </FormGroup>
                        </div>
                        <EnergyHistoryChart deviceId={selectedDeviceId} />
                    </Col>
                </Row>
            )}
        </Container>
        </div>
    );
};

export default UserDashboard;