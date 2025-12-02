import React, { useState } from 'react';
import { Button, Form, FormGroup, Input, Label } from 'reactstrap';
import * as API_AUTH from '../commons/api/auth-api';
import { AuthService } from '../commons/auth-service';
import APIResponseErrorMessage from '../commons/errorhandling/api-response-error-message';
import { jwtDecode } from 'jwt-decode';
import './auth-pages.css';
const LoginPage = ({ history }) => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(null);

    const handleSubmit = (event) => {
        event.preventDefault();
        setError(null);

        const credentials = { email, password };
        API_AUTH.login(credentials, (result, status, err) => {
            if (result && status === 200) {
                const token = result.token;
                let userRole = null;

                try {
                    // Decodăm token-ul pentru a afla rolul
                    const decodedPayload = jwtDecode(token);
                    userRole = decodedPayload.role;
                    console.log("Payload decodat:", decodedPayload);
                    console.log("Rol extras:", userRole);

                } catch (e) {
                    console.error("Eroare la decodarea token-ului JWT:", e);
                    setError({ message: 'Eroare de procesare a token-ului.' });
                    return;
                }

                if (userRole) {
                    // ✅ Salvăm tokenul și rolul în AuthService
                    AuthService.setAuthData(token, userRole);

                    // ✅ Salvăm și userId-ul primit din backend
                    if (result.userId) {
                        localStorage.setItem("userId", result.userId);
                        console.log("User ID salvat în localStorage:", result.userId);
                    } else {
                        console.warn("⚠️ Răspunsul de login nu conține userId!");
                    }

                    // ✅ Redirecționare în funcție de rol
                    if (userRole === 'ADMIN') {
                        window.location.href = '/admin';
                    } else {
                        window.location.href = '/user-dashboard';
                    }

                } else {
                    setError({ message: 'Autentificare eșuată: Rolul lipsește din token.' });
                }
            } else {
                // Mesaje de eroare user-friendly
                let errorMessage = 'Autentificare eșuată.';
                
                if (status === 401) {
                    errorMessage = '❌ Email sau parolă incorectă. Te rugăm să încerci din nou.';
                } else if (status === 404) {
                    errorMessage = '❌ Contul nu există. Verifică email-ul sau înregistrează-te.';
                } else if (status === 403) {
                    errorMessage = '❌ Acces interzis. Contul tău poate fi dezactivat.';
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
                        <h2>Bine ai revenit!</h2>
                        <p>Conectează-te la contul tău</p>
                    </div>
                    
                    <div className="auth-body">
                        {error && (
                            <div className="auth-alert alert-danger">
                                <strong>{error.message}</strong>
                            </div>
                        )}
                        
                        <Form onSubmit={handleSubmit} className="auth-form">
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
                                    placeholder="Introdu parola"
                                    value={password} 
                                    onChange={(e) => setPassword(e.target.value)} 
                                    required 
                                />
                            </FormGroup>
                            
                            <button type="submit" className="auth-submit-btn">
                                Logare
                            </button>
                        </Form>
                    </div>
                    
                    <div className="auth-footer">
                        <p>Nu ai cont? <a href="/register">Înregistrează-te aici</a></p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;