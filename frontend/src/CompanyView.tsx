import { useEffect, useState, type ReactNode } from 'react';
type Company = { companyId: number; longName: string; shortName: string };

type CompanyOverview = {
  company: { companyId: number; longName: string; shortName: string; standardRate: number; totalCosts: number; revenue: number };
  plants: { plantId: number; x: number; y: number; buildCost: number; generationCostPerKWh: number; powerProduced: number }[];
  substations: { substationId: number; plantId: number; x: number; y: number; powerDistributed: number }[];
  transformers: { transformerId: number; substationId: number; x: number; y: number; powerDistributed: number }[];
  customers: { accountNumber: number; name: string; type: string; transformerId: number; powerUsage: number; amountDue: number; customRate: number | null }[];
  employees: { employeeId: number; name: string; startDate: string; hourlyWage: number }[];
  issues: { issueId: number; equipmentType: string; equipmentId: number; employeeId: number; resolved: boolean }[];
  activity: { recordId: number; userId: number; activity: string; timestamp: string }[];
};

function Table({ headings, rows }: { headings: string[]; rows: ReactNode[][] }) {
  if (rows.length === 0) return <p>None created yet.</p>;
  return <div className="view-table-scroll"><table className="view-table">
    <thead><tr>{headings.map(h => <th key={h}>{h}</th>)}</tr></thead>
    <tbody>{rows.map((row, i) => <tr key={i}>{row.map((cell, j) => <td key={j}>{cell}</td>)}</tr>)}</tbody>
  </table></div>;
}

const dollars = (amount: number) => '$' + amount.toFixed(2);
const location = (x: number, y: number) => '(' + x + ', ' + y + ')';

export default function CompanyView() {
  const [companies, setCompanies] = useState<Company[]>([]);
  const [overview, setOverview] = useState<CompanyOverview | null>(null);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    void loadCompanies();
  }, []);

  async function loadCompanies() {
    setMessage('Loading companies...');
    try {
      const response = await fetch('http://localhost:8080/api/companies');
      if (!response.ok) throw new Error('Could not load companies (HTTP ' + response.status + ').');
      setCompanies(await response.json() as Company[]);
      setMessage('');
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not reach the backend.');
    }
  }

  async function loadCompany(companyId: number) {
    setLoading(true);
    setMessage('Loading...');
    setOverview(null);
    try {
      const response = await fetch('http://localhost:8080/api/companies/' + companyId + '/overview');
      if (!response.ok) {
        setMessage(response.status === 404 ? 'Company not found.' : 'Could not load company (HTTP ' + response.status + ').');
        return;
      }
      setOverview(await response.json() as CompanyOverview);
      setMessage('');
    } catch {
      setMessage('Could not reach the backend.');
    } finally {
      setLoading(false);
    }
  }

  return <section className="dashboard-section">
    <h2>Companies</h2>
    <button type="button" onClick={() => void loadCompanies()}>Refresh list</button>
    {companies.length === 0 && !message && <p>No companies created yet.</p>}
    <ul>
      {companies.map(company => <li key={company.companyId}>
        <button type="button" disabled={loading} onClick={() => void loadCompany(company.companyId)}>
          {company.longName} (ID {company.companyId})
        </button>
      </li>)}
    </ul>
    {message && <p role="status">{message}</p>}
    {overview && <>
      <h3>{overview.company.longName} ({overview.company.shortName})</h3>
      <p>Company ID: {overview.company.companyId} · Rate: {dollars(overview.company.standardRate)}/kWh ·
        Revenue: {dollars(overview.company.revenue)} · Costs: {dollars(overview.company.totalCosts)}</p>

      <h3>Plants</h3>
      <Table headings={['ID', 'Location', 'Build cost', 'Generation cost/kWh', 'Power produced']}
        rows={overview.plants.map(p => [p.plantId, location(p.x, p.y), dollars(p.buildCost),
          dollars(p.generationCostPerKWh), p.powerProduced])} />

      <h3>Substations</h3>
      <Table headings={['ID', 'Plant ID', 'Location', 'Power distributed']}
        rows={overview.substations.map(s => [s.substationId, s.plantId, location(s.x, s.y), s.powerDistributed])} />

      <h3>Transformers</h3>
      <Table headings={['ID', 'Substation ID', 'Location', 'Power distributed']}
        rows={overview.transformers.map(t => [t.transformerId, t.substationId, location(t.x, t.y), t.powerDistributed])} />

      <h3>Customers</h3>
      <Table headings={['Account', 'Name', 'Type', 'Transformer', 'Usage (kWh)', 'Amount due', 'Custom rate']}
        rows={overview.customers.map(c => [c.accountNumber, c.name, c.type,
          c.transformerId < 0 ? 'Not connected' : c.transformerId, c.powerUsage,
          dollars(c.amountDue), c.customRate == null ? 'Standard rate' : dollars(c.customRate)])} />

      <h3>Employees</h3>
      <Table headings={['ID', 'Name', 'Start date', 'Hourly wage']}
        rows={overview.employees.map(e => [e.employeeId, e.name, e.startDate, dollars(e.hourlyWage)])} />

      <h3>Equipment issues</h3>
      <Table headings={['ID', 'Equipment', 'Equipment ID', 'Employee', 'Status']}
        rows={overview.issues.map(i => [i.issueId, i.equipmentType, i.equipmentId,
          i.employeeId < 0 ? 'Unassigned' : i.employeeId, i.resolved ? 'Resolved' : 'Open'])} />

      <h3>Activity</h3>
      <Table headings={['When', 'User ID', 'Action']}
        rows={overview.activity.map(record => [new Date(record.timestamp).toLocaleString(), record.userId, record.activity])} />
        
    </>}
  </section>;
}
