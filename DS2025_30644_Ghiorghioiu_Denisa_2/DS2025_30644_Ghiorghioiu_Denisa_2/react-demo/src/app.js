import React from 'react'
import {BrowserRouter as Router, Route, Switch} from 'react-router-dom'
import NavigationBar from './navigation-bar'
import Home from './home/home';
import LoginPage from './home/login-page';
import RegisterPage from './home/register-page';
import ErrorPage from './commons/errorhandling/error-page';
import styles from './commons/styles/project-style.css';
import AdminRoute from './commons/routing/AdminRoute';
import PrivateRoute from './commons/routing/PrivateRoute';
import AdminPage from './admin/pages/admin-page';
import UserDashboard from './person/UserDashboard';

class App extends React.Component {
    render() {
        return (
            <div className={styles.back}>
                <Router>
                    <div>
                        <NavigationBar />
                        <Switch>
                            <Route exact path='/' render={() => <Home/>} />
                            
                            <Route path="/login" render={() => <LoginPage />} />
                            <Route path="/register" render={() => <RegisterPage />} />
                            
                            <PrivateRoute path='/user-dashboard' component={UserDashboard} />
                            
                            <AdminRoute path="/admin" component={AdminPage} />
                            
                            <Route exact path='/error' render={() => <ErrorPage/>} />
                            <Route render={() =><ErrorPage/>} />
                        </Switch>
                    </div>
                </Router>
            </div>
        )
    };
}

export default App;