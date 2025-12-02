// src/commons/routing/AdminRoute.js
import React from 'react';
import { Route, Redirect } from 'react-router-dom';
import { AuthService } from '../auth-service'; // Calea către AuthService

const AdminRoute = ({ component: Component, ...rest }) => (
    <Route
        {...rest}
        render={props =>
            AuthService.isAdmin() ? (
                <Component {...props} />

            ) : (
                <Redirect to={{ pathname: '/', state: { from: props.location } }} />
            )
        }
    />
);

export default AdminRoute;