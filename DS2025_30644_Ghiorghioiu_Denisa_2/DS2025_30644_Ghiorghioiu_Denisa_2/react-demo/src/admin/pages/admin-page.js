// src/admin/pages/AdminPage.js
import React, { useState } from 'react';
import { Container, Row, Col, ButtonGroup, Button, Modal, ModalHeader, ModalBody, ModalFooter, Form, FormGroup, Label, Input, Alert } from 'reactstrap';
import UserList from '../components/UserList';
import DeviceList from '../components/DeviceList';
import { createDevice } from '../api/device-api';
import { registerUserByAdmin } from '../../commons/api/auth-api';
import { AuthService } from '../../commons/auth-service';
import './admin-page.css';
const AdminPage = () => {
    const [activeTab, setActiveTab] = useState('users');

    const [isDeviceModalOpen, setIsDeviceModalOpen] = useState(false);
    const [newDeviceData, setNewDeviceData] = useState({
        userId: '',
        name: '',
        description: '',
        maxConsumption: 0.0
    });

    const [isUserModalOpen, setIsUserModalOpen] = useState(false);
    const [newUserRegData, setNewUserRegData] = useState({
        name: '',
        email: '',
        password: '',
        address: '',
        age: 0,
        role: 'USER' // Adăugăm câmpul pentru rol
    });

    const [modalError, setModalError] = useState(null);
    const [refreshKey, setRefreshKey] = useState(0);

    const toggleDeviceModal = () => {
        setIsDeviceModalOpen(!isDeviceModalOpen);
        setModalError(null);
    };

    const toggleUserModal = () => { // 💡 Funcție nouă
        setIsUserModalOpen(!isUserModalOpen);
        setModalError(null);
    };

    const handleInputChange = (e, formType) => {
        const { name, value } = e.target;

        const setter = formType === 'user' ? setNewUserRegData : setNewDeviceData;

        setter(prevData => ({
            ...prevData,
            [name]: (name === 'maxConsumption' || name === 'age') ? parseFloat(value) || 0 : value
        }));
    };

    const isUUID = (str) => {
        const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;
        return uuidRegex.test(str);
    };

    const handleAddDevice = async () => {
        setModalError(null);
        // ... (Validare Dispozitiv) ...
        if (!newDeviceData.userId || !isUUID(newDeviceData.userId)) {
            setModalError(new Error("ID-ul utilizatorului este obligatoriu și trebuie să fie un format UUID valid."));
            return;
        }
        if (!newDeviceData.name || newDeviceData.maxConsumption <= 0) {
            setModalError(new Error("Numele și Consumul Maxim (pozitiv) sunt obligatorii."));
            return;
        }

        const payload = {
            ...newDeviceData,
            maxConsumption: parseFloat(newDeviceData.maxConsumption)
        };

        try {
            await createDevice(payload);
            setNewDeviceData({ userId: '', name: '', description: '', maxConsumption: 0.0 });
            toggleDeviceModal();
            setRefreshKey(prevKey => prevKey + 1); // Forțează reîncărcarea listei
        } catch (error) {
            console.error("Eroare la adăugarea dispozitivului:", error);
            setModalError(new Error(`Eroare la creare: ${error.message}`));
        }
    };

    const handleRegisterUser = async () => {
        setModalError(null);

        if (!newUserRegData.email || !newUserRegData.password || !newUserRegData.name || newUserRegData.age <= 0) {
            setModalError(new Error("Toate câmpurile (Email, Parolă, Nume, Vârstă > 0) sunt obligatorii."));
            return;
        }

        try {
            await registerUserByAdmin(newUserRegData, newUserRegData.role);

            setNewUserRegData({ name: '', email: '', password: '', address: '', age: 0, role: 'USER' });
            toggleUserModal();
            setRefreshKey(prevKey => prevKey + 1); // Forțează reîncărcarea listei de utilizatori

        } catch (error) {
            console.error("Eroare la înregistrarea utilizatorului:", error);
            setModalError(new Error(`Eroare la înregistrare: ${error.message}`));
        }
    };


    return (
        <div className="admin-dashboard">
        <Container className="mt-4">
            <Row className="admin-header-row"> {/* Aplică clasa de stil */}
                <Col>
                    <h1 className="display-4">Admin Dashboard</h1>
                    <p className="lead">Gestionează utilizatorii și dispozitivele.</p>
                </Col>
            </Row>

            {/* --- Tab Buttons & Add Buttons --- */}
            <Row className="mb-4">
                <Col md="8">
                    <ButtonGroup className="action-buttons-group me-4"> {/* Grupul pentru Tabs */}
                        <Button
                            color={activeTab === 'users' ? 'primary' : 'secondary'}
                            onClick={() => setActiveTab('users')}
                        >
                            👤 Utilizatori
                        </Button>
                        <Button
                            color={activeTab === 'devices' ? 'primary' : 'secondary'}
                            onClick={() => setActiveTab('devices')}
                        >
                            💻 Dispozitive
                        </Button>
                    </ButtonGroup>
                </Col>
                <Col md="4" className="text-end"> {/* Butoanele de adăugare în dreapta */}
                    {activeTab === 'users' && (
                        <Button color="info" onClick={toggleUserModal}>
                            ➕ Adaugă Utilizator
                        </Button>
                    )}
                    {activeTab === 'devices' && (
                        <Button color="success" onClick={toggleDeviceModal}>
                            ➕ Adaugă Dispozitiv
                        </Button>
                    )}
                </Col>
            </Row>

            {/* --- Dynamic Section --- */}
            <Row className="mt-4">
                <Col md="12" className="content-section">
                    {activeTab === 'users' && <UserList refreshTrigger={refreshKey} />}
                    {activeTab === 'devices' && <DeviceList key={refreshKey} />}
                </Col>
            </Row>

            {/* --- MODAL PENTRU ADAUGARE UTILIZATOR (NOU) --- */}
            <Modal isOpen={isUserModalOpen} toggle={toggleUserModal}>
                <ModalHeader toggle={toggleUserModal}>Înregistrare Utilizator Nou</ModalHeader>
                <ModalBody>
                    {modalError && <Alert color="danger">{modalError.message}</Alert>}
                    <Form>
                        <FormGroup className="mb-3">
                            <Label for="regName">Nume Complet</Label>
                            <Input type="text" name="name" id="regName" value={newUserRegData.name} onChange={(e) => handleInputChange(e, 'user')} placeholder="Numele utilizatorului" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="regEmail">Email</Label>
                            <Input type="email" name="email" id="regEmail" value={newUserRegData.email} onChange={(e) => handleInputChange(e, 'user')} placeholder="exemplu@domeniu.ro" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="regPassword">Parolă</Label>
                            <Input type="password" name="password" id="regPassword" value={newUserRegData.password} onChange={(e) => handleInputChange(e, 'user')} placeholder="Parolă" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="regAddress">Adresă</Label>
                            <Input type="text" name="address" id="regAddress" value={newUserRegData.address} onChange={(e) => handleInputChange(e, 'user')} placeholder="Strada, Orașul" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="regAge">Vârstă</Label>
                            <Input type="number" name="age" id="regAge" value={newUserRegData.age} onChange={(e) => handleInputChange(e, 'user')} placeholder="Vârstă" min="0" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="regRole">Rol</Label>
                            <Input type="select" name="role" id="regRole" value={newUserRegData.role} onChange={(e) => handleInputChange(e, 'user')} >
                                <option value="USER">USER</option>
                                <option value="ADMIN">ADMIN</option>
                            </Input>
                        </FormGroup>
                    </Form>
                </ModalBody>
                <ModalFooter>
                    <Button color="success" onClick={handleRegisterUser}>
                        Înregistrează
                    </Button>{' '}
                    <Button color="secondary" onClick={toggleUserModal}>
                        Anulează
                    </Button>
                </ModalFooter>
            </Modal>

            {/* --- Modal pentru Adăugare Dispozitiv (Versiunea existentă, redenumită) --- */}
            <Modal isOpen={isDeviceModalOpen} toggle={toggleDeviceModal}>
                <ModalHeader toggle={toggleDeviceModal}>Adaugă Dispozitiv Nou</ModalHeader>
                <ModalBody>
                    {modalError && <Alert color="danger">{modalError.message}</Alert>}
                    <Form>
                        <FormGroup className="mb-3">
                            <Label for="userId">ID Utilizator (UUID)</Label>
                            <Input type="text" name="userId" id="userId" value={newDeviceData.userId} onChange={(e) => handleInputChange(e, 'device')} placeholder="812e61df-1b4f-4fcc-92bc-58526056b5b4" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="name">Nume Dispozitiv</Label>
                            <Input type="text" name="name" id="name" value={newDeviceData.name} onChange={(e) => handleInputChange(e, 'device')} placeholder="Laptop Lenovo varianta noua" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="description">Descriere</Label>
                            <Input type="textarea" name="description" id="description" value={newDeviceData.description} onChange={(e) => handleInputChange(e, 'device')} placeholder="Device personal pentru birou" />
                        </FormGroup>
                        <FormGroup className="mb-3">
                            <Label for="maxConsumption">Consum Maxim (kWh)</Label>
                            <Input type="number" name="maxConsumption" id="maxConsumption" value={newDeviceData.maxConsumption} onChange={(e) => handleInputChange(e, 'device')} step="0.01" placeholder="50.5" min="0" />
                        </FormGroup>
                    </Form>
                </ModalBody>
                <ModalFooter>
                    <Button color="success" onClick={handleAddDevice}>
                        Creează
                    </Button>{' '}
                    <Button color="secondary" onClick={toggleDeviceModal}>
                        Anulează
                    </Button>
                </ModalFooter>
            </Modal>
        </Container>
        </div>
    );
};

export default AdminPage;