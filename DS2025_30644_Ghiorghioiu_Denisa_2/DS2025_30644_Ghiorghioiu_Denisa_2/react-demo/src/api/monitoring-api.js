// API pentru Monitoring Microservice

const API_BASE_URL = 'http://localhost/api/monitoring';


const getAuthToken = () => {
  return localStorage.getItem('jwt_token');
};

export const getAllHourlyData = async () => {
  const token = getAuthToken();
  
  const response = await fetch(`${API_BASE_URL}/all`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    }
  });

  if (!response.ok) {
    throw new Error(`Eroare la fetch-ul datelor de monitoring (status ${response.status})`);
  }

  return response.json();
};


export const getDeviceHourlyData = async (deviceId) => {
  const token = getAuthToken();
  
  const response = await fetch(`${API_BASE_URL}/device/${deviceId}/hourly`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    }
  });

  if (!response.ok) {
    throw new Error(`Eroare la fetch-ul datelor device (status ${response.status})`);
  }

  return response.json();
};


export const getDailyConsumption = async (deviceId, date) => {
  const token = getAuthToken();
  
  const response = await fetch(`${API_BASE_URL}/devices/${deviceId}/daily?date=${date}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    }
  });

  if (!response.ok) {
    throw new Error(`Eroare la fetch-ul datelor zilnice (status ${response.status})`);
  }

  return response.json();
};

export const getUserDevices = async () => {
  const token = getAuthToken();
  
  const response = await fetch(`${API_BASE_URL}/user/devices`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    }
  });

  if (!response.ok) {
    throw new Error(`Eroare la fetch-ul device-urilor utilizatorului (status ${response.status})`);
  }

  return response.json();
};
