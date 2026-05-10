import React, { useEffect, useState } from 'react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell,
} from 'recharts';
import { getNetworkSummary } from '../api/analytics';
import { NetworkSummaryResponse } from '../types';

const AnalyticsPage: React.FC = () => {
  const [summary, setSummary] = useState<NetworkSummaryResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getNetworkSummary()
      .then((data) => {
        setSummary(data);
        setLoading(false);
      })
      .catch(() => {
        setError('Failed to load analytics.');
        setLoading(false);
      });
  }, []);

  const KPI = ({ label, value, color }: { label: string; value: any; color: string }) => (
    <div className="csx-card" style={{ borderTop: `3px solid ${color}` }}>
      <div className="csx-card-body text-center">
        <div style={{ fontSize: 32, fontWeight: 800, color }}>{value ?? '—'}</div>
        <div style={{ fontSize: 13, color: 'var(--text-muted)', marginTop: 4, fontWeight: 600 }}>{label}</div>
      </div>
    </div>
  );

  // Build chart datasets from the summary
  const barData = summary
    ? [
        { name: 'Policies', value: summary.totalPolicies ?? 0, fill: '#3b82f6' },
        { name: 'Claims', value: summary.totalClaims ?? 0, fill: '#8b5cf6' },
        { name: 'Assessments', value: summary.totalAssessments ?? 0, fill: '#06b6d4' },
        { name: 'Adjudications', value: summary.totalAdjudications ?? 0, fill: '#f59e0b' },
        { name: 'Settlements', value: summary.totalSettlements ?? 0, fill: '#10b981' },
        { name: 'Fraud Checks', value: summary.totalFraudChecks ?? 0, fill: '#ef4444' },
      ]
    : [];

  // Pie shows the proportion of work each microservice has produced
  const pieData = barData.filter((d) => d.value > 0);

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <h2 style={{ fontWeight: 700, color: 'var(--text-primary)', marginBottom: 24 }}>Analytics</h2>

      {error && <div className="alert alert-danger">{error}</div>}

      {loading ? (
        <div className="kpi-grid">
          {[...Array(6)].map((_, i) => (
            <div key={i} className="csx-card">
              <div className="csx-card-body">
                <div className="skeleton" style={{ height: 36, width: '60%', margin: '0 auto 8px' }} />
                <div className="skeleton" style={{ height: 14, width: '80%', margin: '0 auto' }} />
              </div>
            </div>
          ))}
        </div>
      ) : summary ? (
        <>
          <div className="kpi-grid">
            <KPI label="Total Claims" value={summary.totalClaims} color="var(--primary)" />
            <KPI label="Total Policies" value={summary.totalPolicies} color="var(--accent)" />
            <KPI label="Total Settlements" value={summary.totalSettlements} color="var(--success)" />
            <KPI label="Adjudications" value={summary.totalAdjudications} color="var(--warning)" />
            <KPI label="Fraud Checks" value={summary.totalFraudChecks} color="var(--danger)" />
            {summary.totalAssessments !== undefined && (
              <KPI label="Assessments" value={summary.totalAssessments} color="#8b5cf6" />
            )}
          </div>

          {/* Bar chart - record counts per microservice */}
          <div className="csx-card mt-4">
            <div className="csx-card-header">
              <span>Records by Service</span>
            </div>
            <div className="csx-card-body" style={{ height: 320 }}>
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={barData} margin={{ top: 16, right: 24, left: 0, bottom: 8 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis tick={{ fontSize: 12 }} allowDecimals={false} />
                  <Tooltip cursor={{ fill: 'rgba(99, 102, 241, 0.08)' }} />
                  <Bar dataKey="value" radius={[6, 6, 0, 0]}>
                    {barData.map((entry, idx) => (
                      <Cell key={idx} fill={entry.fill} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Pie chart - share of total records */}
          {pieData.length > 0 && (
            <div className="csx-card mt-4">
              <div className="csx-card-header">
                <span>Workload Distribution</span>
              </div>
              <div className="csx-card-body" style={{ height: 360 }}>
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={pieData}
                      dataKey="value"
                      nameKey="name"
                      cx="50%"
                      cy="50%"
                      outerRadius={120}
                      innerRadius={60}
                      label={(entry: any) => `${entry.name}: ${entry.value}`}
                    >
                      {pieData.map((entry, idx) => (
                        <Cell key={idx} fill={entry.fill} />
                      ))}
                    </Pie>
                    <Tooltip />
                    <Legend verticalAlign="bottom" />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}

          {/* Raw data table - kept for completeness */}
          <div className="csx-card mt-4">
            <div className="csx-card-header">
              <span>All Metrics</span>
            </div>
            <div className="csx-card-body p-0">
              <table className="csx-table">
                <thead>
                  <tr>
                    <th>Metric</th>
                    <th>Value</th>
                  </tr>
                </thead>
                <tbody>
                  {Object.entries(summary).map(([k, v]) => (
                    <tr key={k}>
                      <td style={{ textTransform: 'capitalize' }}>{k.replace(/([A-Z])/g, ' $1').trim()}</td>
                      <td style={{ fontWeight: 600 }}>{String(v)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      ) : null}
    </div>
  );
};

export default AnalyticsPage;
