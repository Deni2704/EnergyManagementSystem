# 📊 Integrare Monitoring în Frontend

## Fișiere create:
- ✅ `src/api/monitoring-api.js` - API client
- ✅ `src/components/MonitoringDashboard.js` - Componenta principală
- ✅ `src/components/MonitoringDashboard.css` - Stiluri

## Pași pentru integrare:

### 1. Adaugă ruta în App.js

Deschide `src/App.js` și adaugă:

```javascript
import MonitoringDashboard from './components/MonitoringDashboard';

// În secțiunea de rute, adaugă:
<Route path="/monitoring" element={<MonitoringDashboard />} />
```

### 2. Adaugă link în navigare

În componenta ta de navigare (navbar/menu), adaugă:

```javascript
<Link to="/monitoring">📊 Monitoring</Link>
```

Sau dacă folosești butoane:

```javascript
<button onClick={() => navigate('/monitoring')}>
  📊 Monitoring
</button>
```

### 3. Exemplu complet pentru App.js:

```javascript
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import MonitoringDashboard from './components/MonitoringDashboard';
// ... alte importuri

function App() {
  return (
    <Router>
      <nav>
        <Link to="/">Home</Link>
        <Link to="/users">Users</Link>
        <Link to="/devices">Devices</Link>
        <Link to="/monitoring">📊 Monitoring</Link>  {/* NOU */}
      </nav>

      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/users" element={<UserList />} />
        <Route path="/devices" element={<DeviceList />} />
        <Route path="/monitoring" element={<MonitoringDashboard />} />  {/* NOU */}
      </Routes>
    </Router>
  );
}
```

### 4. Rebuild frontend

După ce ai făcut modificările:

```bash
cd react-demo
npm run build
cd ..
docker-compose restart frontend-app
```

## Verificare:

1. Accesează: http://localhost/monitoring
2. Ar trebui să vezi dashboard-ul de monitoring
3. Dacă nu există date, pornește Device Simulator

## Troubleshooting:

### Eroare 403 Forbidden
- Asigură-te că ești logat
- Token-ul JWT trebuie să fie valid

### Nu apar date
- Verifică că Monitoring Service rulează: `docker logs monitoring-demo`
- Verifică că Device Simulator trimite date
- Verifică RabbitMQ Management UI: http://localhost:15672

### Eroare CORS
- Verifică că `monitoring-router` are middleware `cors-auth` în `dynamic/path.yml`
