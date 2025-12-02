import React, { useEffect, useState } from 'react';
import {
    DropdownItem,
    DropdownMenu,
    DropdownToggle,
    Nav,
    Navbar,
    NavLink,
    UncontrolledDropdown
} from 'reactstrap';
import { AuthService } from './commons/auth-service';

const NavigationBar = () => {
    const [isLoggedIn, setIsLoggedIn] = useState(false);
    const [userRole, setUserRole] = useState(null);

    useEffect(() => {
        const checkAuth = () => {
            const authenticated = AuthService.isAuthenticated();
            const role = AuthService.getRole();
            setIsLoggedIn(authenticated);
            setUserRole(role);
        };
        
        checkAuth();
        
        // Verifică periodic dacă s-a schimbat starea de autentificare
        const interval = setInterval(checkAuth, 500);
        return () => clearInterval(interval);
    }, []);

    const handleLogout = () => {
        AuthService.logout();
        setIsLoggedIn(false);
        setUserRole(null);
    };

    return (
        <Navbar color="dark" dark expand="md" className="px-3">
            <NavLink href="/" style={{ color: 'white', fontWeight: 'bold', marginRight: '2rem' }}>
                Energy Management System
            </NavLink>
            
            <Nav className="ms-auto" navbar>
                {isLoggedIn && (
                    <>
                        {userRole === 'ADMIN' && (
                            <NavLink href="/admin" style={{ color: 'white', marginRight: '1rem' }}>
                                Admin Panel
                            </NavLink>
                        )}
                        {userRole === 'USER' && (
                            <NavLink href="/user-dashboard" style={{ color: 'white', marginRight: '1rem' }}>
                                Dashboard
                            </NavLink>
                        )}
                    </>
                )}
                
                <UncontrolledDropdown nav inNavbar>
                    <DropdownToggle nav caret style={{ color: 'white' }}>
                        {isLoggedIn ? userRole : 'Account'}
                    </DropdownToggle>

                    <DropdownMenu end>
                        {!isLoggedIn ? (
                            <>
                                <DropdownItem href="/login">
                                    Log in
                                </DropdownItem>
                                <DropdownItem href="/register">
                                    Register
                                </DropdownItem>
                            </>
                        ) : (
                            <>
                                <DropdownItem header>
                                    Logged in as {userRole}
                                </DropdownItem>
                                <DropdownItem divider />
                                <DropdownItem onClick={handleLogout}>
                                    Log Out
                                </DropdownItem>
                            </>
                        )}
                    </DropdownMenu>
                </UncontrolledDropdown>
            </Nav>
        </Navbar>
    );
};

export default NavigationBar;
