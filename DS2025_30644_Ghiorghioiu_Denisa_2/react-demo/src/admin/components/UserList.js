// src/admin/components/UserList.js
import React, { useEffect, useState } from 'react';
import {
    Table,
    Button,
    Spinner,
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    Form,
    FormGroup,
    Label,
    Input,
    Alert
} from 'reactstrap';
import * as API_USER from '../api/user-api';
import APIResponseErrorMessage from '../../commons/errorhandling/api-response-error-message';

const UserList = ({ refreshTrigger }) => {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [selectedUser, setSelectedUser] = useState(null);
    const [isEditModalOpen, setIsEditModalOpen] = useState(false);

    useEffect(() => {
        fetchUsers();
    }, [refreshTrigger]);

    const fetchUsers = async () => {
        try {
            setLoading(true);
            const result = await API_USER.getAllUsers();
            setUsers(result);
        } catch (err) {
            setError(err);
        } finally {
            setLoading(false);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Sigur vrei să ștergi acest utilizator?")) return;
        try {
            await API_USER.deleteUser(id);
            setUsers(users.filter(u => u.id !== id));
        } catch (err) {
            alert("Eroare la ștergere: " + err.message);
        }
    };

    const handleEditClick = (user) => {
        setSelectedUser({ ...user });
        setIsEditModalOpen(true);
    };

    const handleEditSave = async () => {
        try {
            await API_USER.updateUser(selectedUser.id, selectedUser);
            setUsers(users.map(u => (u.id === selectedUser.id ? selectedUser : u)));
            setIsEditModalOpen(false);
        } catch (err) {
            alert("Eroare la actualizare: " + err.message);
        }
    };

    if (loading) {
        return (
            <div className="text-center mt-4">
                <Alert color="info">Se încarcă lista de utilizatori...</Alert>
            </div>
        );
    }    if (error) return <APIResponseErrorMessage error={error} errorStatus={error.status} />;

    return (
        <div>
            <h3>Management Utilizatori</h3>
            <Table striped responsive hover className="mt-3">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Nume</th>
                    <th>Vârstă</th>
                    <th>Acțiuni</th>
                </tr>
                </thead>
                <tbody>
                {users.length === 0 ? (
                    <tr><td colSpan="4">Nu există utilizatori înregistrați.</td></tr>
                ) : (
                    users.map((user) => (
                        <tr key={user.id}>
                            <td>{user.id}</td>
                            <td>{user.name}</td>
                            <td>{user.age}</td>
                            <td>
                                <Button
                                    color="warning"
                                    size="sm"
                                    className="me-2"
                                    onClick={() => handleEditClick(user)}
                                >
                                    Editează
                                </Button>
                                <Button
                                    color="danger"
                                    size="sm"
                                    onClick={() => handleDelete(user.id)}
                                >
                                    Șterge
                                </Button>
                            </td>
                        </tr>
                    ))
                )}
                </tbody>
            </Table>

            {/* Modal pentru Editare */}
            <Modal isOpen={isEditModalOpen} toggle={() => setIsEditModalOpen(false)}>
                <ModalHeader toggle={() => setIsEditModalOpen(false)}>Editează utilizator</ModalHeader>
                <ModalBody>
                    {selectedUser && (
                        <Form>
                            <FormGroup>
                                <Label for="name">Nume</Label>
                                <Input
                                    id="name"
                                    value={selectedUser.name}
                                    onChange={(e) => setSelectedUser({ ...selectedUser, name: e.target.value })}
                                />
                            </FormGroup>
                            <FormGroup>
                                <Label for="age">Vârstă</Label>
                                <Input
                                    type="number"
                                    id="age"
                                    value={selectedUser.age}
                                    onChange={(e) => setSelectedUser({ ...selectedUser, age: e.target.value })}
                                />
                            </FormGroup>
                        </Form>
                    )}
                </ModalBody>
                <ModalFooter>
                    <Button color="primary" onClick={handleEditSave}>Salvează</Button>{' '}
                    <Button color="secondary" onClick={() => setIsEditModalOpen(false)}>Anulează</Button>
                </ModalFooter>
            </Modal>
        </div>
    );
};

export default UserList;
