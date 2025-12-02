import React from 'react';
import './home.css';

const Home = () => {
    return (
        <div className="home-page">
            {/* Hero Section */}
            <section className="hero-section">
                <div className="hero-content">
                    <div className="hero-badge">⚡ Smart Energy Management</div>
                    <h1 className="hero-title">
                        Energy Management System
                    </h1>
                    <p className="hero-description">
                        Design and implement an Energy Management System that permits authenticated users
                        to access, monitor, and manage smart energy metering devices.
                    </p>
                    <div className="hero-buttons">
                        <a href="/login" className="btn-primary">
                            <span>Login</span>
                            <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
                                <path d="M7.5 15L12.5 10L7.5 5" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                            </svg>
                        </a>
                        <a href="/register" className="btn-secondary">
                            Register
                        </a>
                    </div>
                </div>
            </section>
        </div>
    );
};

export default Home;