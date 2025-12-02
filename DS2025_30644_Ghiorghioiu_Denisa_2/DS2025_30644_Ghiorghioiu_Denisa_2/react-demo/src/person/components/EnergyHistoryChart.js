import React, { useState, useEffect } from 'react';
import { Card, CardBody, CardTitle, Form, FormGroup, Label, Input, Alert } from 'reactstrap';
import { Line } from 'react-chartjs-2';
import * as MonitoringAPI from '../../api/monitoring-api';
import './EnergyHistoryChart.css';

const EnergyHistoryChart = ({ deviceId }) => {
    const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
    const [energyData, setEnergyData] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    useEffect(() => {
        if (deviceId && selectedDate) {
            fetchEnergyData();
        }
    }, [deviceId, selectedDate]);

    const fetchEnergyData = async () => {
        try {
            setLoading(true);
            setError(null);
            const data = await MonitoringAPI.getDailyConsumption(deviceId, selectedDate);
            setEnergyData(data);
        } catch (err) {
            setError('Eroare la încărcarea datelor de consum');
            console.error(err);
        } finally {
            setLoading(false);
        }
    };
    const sortedEnergyData = energyData.sort((a, b) =>
        new Date(a.hourTimestamp) - new Date(b.hourTimestamp)
    );
    const chartData = {
        labels: sortedEnergyData.map(d => {
            // Extrage ora (HH:MM) direct din șirul de caractere ISO
            return d.hourTimestamp.substring(11, 16);
        }),
        datasets: [
            {
                label: 'Consum Energetic (kWh)',
                data: sortedEnergyData.map(d => d.totalConsumption),
                borderColor: 'rgb(75, 192, 192)',
                backgroundColor: 'rgba(75, 192, 192, 0.5)',
                tension: 0.1
            }
        ]
    };

    const chartOptions = {
        responsive: true,
        maintainAspectRatio: false,
        title: {
            display: true,
            text: `Consum Energetic - ${selectedDate}`
        },
        legend: {
            display: true,
            position: 'top'
        },
        scales: {
            yAxes: [{
                ticks: {
                    beginAtZero: true
                },
                scaleLabel: {
                    display: true,
                    labelString: 'Energie (kWh)'
                }
            }],
            xAxes: [{
                scaleLabel: {
                    display: true,
                    labelString: 'Ora'
                }
            }]
        }
    };

    return (
        <Card className="energy-chart-card">
            <CardBody>
                <CardTitle tag="h5">📊 Istoric Consum Energetic</CardTitle>
                
                <div className="energy-chart-controls">
                <Form>
                    <FormGroup>
                        <Label for="dateSelect">Selectează Data:</Label>
                        <Input
                            type="date"
                            id="dateSelect"
                            value={selectedDate}
                            onChange={(e) => setSelectedDate(e.target.value)}
                            max={new Date().toISOString().split('T')[0]}
                        />
                    </FormGroup>
                </Form>
                </div>

                {loading && <Alert className="chart-alert" color="info">⏳ Se încarcă datele...</Alert>}
                {error && <Alert className="chart-alert" color="danger">❌ {error}</Alert>}
                
                {!loading && !error && energyData.length === 0 && (
                    <Alert className="chart-alert" color="warning">⚠️ Nu există date pentru data selectată</Alert>
                )}
                
                {!loading && !error && energyData.length > 0 && (
                    <div className="chart-container" style={{ height: '400px' }}>
                        <Line data={chartData} options={chartOptions} />
                    </div>
                )}
            </CardBody>
        </Card>
    );
};

export default EnergyHistoryChart;
