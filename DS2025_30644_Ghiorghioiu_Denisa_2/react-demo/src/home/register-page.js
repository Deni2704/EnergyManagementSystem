import React, { useState } from 'react';
import { Button, Form, FormGroup, Input, Label, Alert } from 'reactstrap';
import * as API_AUTH from '../commons/api/auth-api';
import APIResponseErrorMessage from '../commons/errorhandling/api-response-error-message';
import './auth-pages.css';

const RegisterPage = ({ history }) => {
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [address, setAddress] = useState('');
    const [age, setAge] = useState('');
    const [successMessage, setSuccessMessage] = useState(null);
    const [error, setError] = useState(null);

    const handleSubmit = (event) => {
        event.preventDefault();
        setError(null);
        setSuccessMessage(null);

        const userData = { name, email, password, address, age: parseInt(age) };

        API_AUTH.registerUser(userData, (result, status, err) => {
            if (result && status === 200) {
                setSuccessMessage('✅ Înregistrare reușită! Poți să te loghezi acum.');
                // Curățare formular
                setName(''); setEmail(''); setPassword(''); setAddress(''); setAge('');
                
                // Redirect la login după 2 secunde
                setTimeout(() => {
                    window.location.href = '/login';
                }, 2000);
            } else {
                // Mesaje de eroare user-friendly
                let errorMessage = 'Înregistrare eșuată. Verificați datele.';
                
                if (status === 409) {
                    errorMessage = '❌ Email-ul este deja înregistrat. Încearcă să te loghezi sau folosește alt email.';
                } else if (status === 400) {
                    errorMessage = '❌ Date invalide. Verifică că toate câmpurile sunt completate corect.';
                } else if (status === 500) {
                    errorMessage = '❌ Eroare de server. Te rugăm să încerci mai târziu.';
                } else if (!status) {
                    errorMessage = '❌ Nu se poate conecta la server. Verifică conexiunea la internet.';
                } else if (err && err.message) {
                    errorMessage = `❌ ${err.message}`;
                }
                
                setError({ message: errorMessage, status: status });
            }
        });
    };

    return (
        <div className="auth-page">
            <div className="auth-container">
                <div className="auth-card">
                    <div className="auth-header">
                        <h2>Creează cont nou</h2>
                        <p>Completează datele pentru a te înregistra</p>
                    </div>
                    
                    <div className="auth-body">
                        {successMessage && (
                            <div className="auth-alert alert-success">
                                <strong>{successMessage}</strong>
                                <p style={{ marginTop: '0.5rem', marginBottom: 0, fontSize: '0.9rem' }}>
                                    Redirecționare către login...
                                </p>
                            </div>
                        )}
                        
                        {error && (
                            <div className="auth-alert alert-danger">
                                <strong>{error.message}</strong>
                            </div>
                        )}
                        
                        <Form onSubmit={handleSubmit} className="auth-form">
                            <FormGroup>
                                <Label for="name">Nume complet</Label>
                                <Input 
                                    type="text" 
                                    name="name" 
                                    id="name" 
                                    placeholder="Ion Popescu"
                                    value={name} 
                                    onChange={(e) => setName(e.target.value)} 
                                    required 
                                />
                            </FormGroup>
                            
                            <FormGroup>
                                <Label for="email">Email</Label>
                                <Input 
                                    type="email" 
                                    name="email" 
                                    id="email" 
                                    placeholder="exemplu@email.com"
                                    value={email} 
                                    onChange={(e) => setEmail(e.target.value)} 
                                    required 
                                />
                            </FormGroup>
                            
                            <FormGroup>
                                <Label for="password">Parolă</Label>
                                <Input 
                                    type="password" 
                                    name="password" 
                                    id="password" 
                                    placeholder="Minim 6 caractere"
                                    value={password} 
                                    onChange={(e) => setPassword(e.target.value)} 
                                    required 
                                />
                            </FormGroup>
                            
                            <FormGroup>
                                <Label for="address">Adresă</Label>
                                <Input 
                                    type="text" 
                                    name="address" 
                                    id="address" 
                                    placeholder="Str. Exemplu, Nr. 1"
                                    value={address} 
                                    onChange={(e) => setAddress(e.target.value)} 
                                    required 
                                />
                            </FormGroup>
                            
                            <FormGroup>
                                <Label for="age">Vârstă</Label>
                                <Input 
                                    type="number" 
                                    name="age" 
                                    id="age" 
                                    placeholder="18"
                                    value={age} 
                                    onChange={(e) => setAge(e.target.value)} 
                                    required 
                                />
                            </FormGroup>
                            
                            <button type="submit" className="auth-submit-btn">
                                Înregistrare
                            </button>
                        </Form>
                    </div>
                    
                    <div className="auth-footer">
                        <p>Ai deja cont? <a href="/login">Loghează-te aici</a></p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default RegisterPage;