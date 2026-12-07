import { useState, type SyntheticEvent } from 'react';
import './App.css';
import CompanyView from './CompanyView';

type Field = { name: string; label: string; kind?: 'text' | 'number' | 'date' | 'select'; optional?: boolean };
const n = (name: string, label: string): Field => ({ name, label });
const t = (name: string, label: string): Field => ({ name, label, kind: 'text' });

const setupFields: Record<string, Field[]> = {
  Company: [t('longName', 'Company name'), t('shortName', 'Short name'), n('rate', 'Standard rate')],
  Plant: [n('companyId', 'Company ID'), n('plantId', 'Plant ID'), n('x', 'X coordinate'), n('y', 'Y coordinate'), n('buildCost', 'Build cost'), n('generationCostPerKWh', 'Generation cost per kWh')],
  Substation: [n('plantId', 'Plant ID'), n('substationId', 'Substation ID'), n('x', 'X coordinate'), n('y', 'Y coordinate'), n('buildCost', 'Build cost'), n('maintenanceCost', 'Maintenance cost')],
  Transformer: [n('substationId', 'Substation ID'), n('transformerId', 'Transformer ID'), n('x', 'X coordinate'), n('y', 'Y coordinate'), n('installCost', 'Install cost'), n('maintenanceCost', 'Maintenance cost')],
  Customer: [n('companyId', 'Company ID'), n('accountNumber', 'Account number'), t('name', 'Name'), t('type', 'Customer type'), n('x', 'X coordinate'), n('y', 'Y coordinate'), { ...n('customRate', 'Custom rate'), optional: true }],
  Employee: [n('companyId', 'Company ID'), n('employeeId', 'Employee ID'), t('name', 'Name'), { name: 'startDate', label: 'Start date', kind: 'date' }, n('hourlyWage', 'Hourly wage')],
  'Connect customer': [n('accountNumber', 'Account number'), n('transformerId', 'Transformer ID')],
};
const issueFields: Record<string, Field[]> = {
  'Create Issue': [n('companyId', 'Company ID'), n('issueId', 'Issue ID'), { name: 'equipmentType', label: 'Equipment type', kind: 'select' }, n('equipmentId', 'Equipment ID'), n('hoursRequired', 'Hours required'), n('materialCost', 'Material cost')],
  'Dispatch Employee': [n('issueId', 'Issue ID'), n('employeeId', 'Employee ID')],
  'Resolve Issue': [n('issueId', 'Issue ID')],
};
const powerFields = [n('accountNumber', 'Account number'), n('kWh', 'Requested kWh')];
const billingFields = [n('companyId', 'Company ID')];

function DashboardFields({ fields }: { fields: Field[] }) {
  return <div className="dashboard-fields">
    {fields.map(field => <label key={field.name}>{field.label}
      {field.kind === 'select'
        ? <select name={field.name} required><option value="">Select equipment type</option>
            {['POWER_PLANT', 'SUBSTATION', 'TRANSFORMER'].map(type => <option key={type} value={type}>{type}</option>)}
          </select>
        : <input name={field.name} type={field.kind ?? 'number'} required={!field.optional}
            step={field.kind === 'number' ? 'any' : undefined} />}
    </label>)}
  </div>;
}

function values(fields: Field[], data: FormData): Record<string, string | number | null> {
  const result: Record<string, string | number | null> = {};
  for (const field of fields) {
    const raw = String(data.get(field.name) ?? '').trim();
    result[field.name] = field.kind === 'text' || field.kind === 'date' || field.kind === 'select'
      ? raw : raw === '' ? null : Number(raw);
  }
  return result;
}

// Most controller actions return HTTP 200 with no body. Only Company returns JSON.
async function send(path: string, method: 'POST' | 'PUT', userId: number, body?: object): Promise<unknown> {
  const response = await fetch('http://localhost:8080/api' + path, {
    method,
    headers: { 'X-User-Id': String(userId), ...(body ? { 'Content-Type': 'application/json' } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await response.text();
  let result: { message?: string; longName?: string; companyId?: number } = {};
  if (text) {
    try { result = JSON.parse(text); } catch { result.message = text; }
  }
  if (!response.ok) throw new Error(result.message || 'Request failed (HTTP ' + response.status + ').');
  return result;
}

function Dashboard({ user, onSignOut }: { user: { userId: number; username: string }; onSignOut: () => void }) {
  const [setupType, setSetupType] = useState('Company');
  const [issueAction, setIssueAction] = useState('Create Issue');
  const [actionMessage, setActionMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const [page, setPage] = useState<'actions' | 'view'>('actions');

  async function perform(event: SyntheticEvent<HTMLFormElement>, path: string, method: 'POST' | 'PUT', body?: object) {
    event.preventDefault();
    const form = event.currentTarget;
    setBusy(true);
    setActionMessage('Submitting...');
    try {
      const response = await send(path, method, user.userId, body) as { longName?: string; companyId?: number };
      setActionMessage(response.longName
        ? 'Created ' + response.longName + ' (ID ' + response.companyId + ').'
        : 'Action completed successfully.');
      form.reset();
    } catch (error) {
      setActionMessage(error instanceof Error ? error.message : 'Could not reach the backend.');
    } finally {
      setBusy(false);
    }
  }

  function submitSetup(event: SyntheticEvent<HTMLFormElement>) {
    const v = values(setupFields[setupType], new FormData(event.currentTarget));
    let path = '';
    let method: 'POST' | 'PUT' = 'POST';
    let body: object;
    switch (setupType) {
      case 'Company':
        path = '/companies';
        body = { longName: v.longName, shortName: v.shortName, rate: v.rate };
        break;
      case 'Plant':
        path = '/companies/' + v.companyId + '/plants';
        body = { plantId: v.plantId, x: v.x, y: v.y, buildCost: v.buildCost, generationCostPerKWh: v.generationCostPerKWh };
        break;
      case 'Substation':
        path = '/plants/' + v.plantId + '/substations';
        body = { id: v.substationId, x: v.x, y: v.y, buildCost: v.buildCost, maintenanceCost: v.maintenanceCost };
        break;
      case 'Transformer':
        path = '/substations/' + v.substationId + '/transformers';
        body = { id: v.transformerId, x: v.x, y: v.y, buildCost: v.installCost, maintenanceCost: v.maintenanceCost };
        break;
      case 'Customer':
        path = '/companies/' + v.companyId + '/customers';
        body = { accountNumber: v.accountNumber, name: v.name, type: v.type, x: v.x, y: v.y, customRate: v.customRate };
        break;
      case 'Employee':
        path = '/companies/' + v.companyId + '/employees';
        body = { employeeId: v.employeeId, name: v.name, startDate: v.startDate, hourlyWage: v.hourlyWage };
        break;
      case 'Connect customer':
        path = '/customers/' + v.accountNumber + '/transformer';
        method = 'PUT';
        body = { transformerId: v.transformerId };
        break;
      default:
        event.preventDefault();
        return;
    }
    void perform(event, path, method, body);
  }

  function submitIssue(event: SyntheticEvent<HTMLFormElement>) {
    const v = values(issueFields[issueAction], new FormData(event.currentTarget));
    if (issueAction === 'Create Issue') {
      void perform(event, '/companies/' + v.companyId + '/issues', 'POST', {
        issueId: v.issueId, equipmentType: v.equipmentType, equipmentId: v.equipmentId,
        hoursRequired: v.hoursRequired, materialCost: v.materialCost,
      });
    } else if (issueAction === 'Dispatch Employee') {
      void perform(event, '/issues/' + v.issueId + '/dispatch', 'POST', { employeeId: v.employeeId });
    } else {
      void perform(event, '/issues/' + v.issueId + '/resolve', 'POST');
    }
  }

  function submitPower(event: SyntheticEvent<HTMLFormElement>) {
    const v = values(powerFields, new FormData(event.currentTarget));
    void perform(event, '/customers/' + v.accountNumber + '/power', 'POST', { kWh: v.kWh });
  }

  function submitBilling(event: SyntheticEvent<HTMLFormElement>) {
    const v = values(billingFields, new FormData(event.currentTarget));
    void perform(event, '/companies/' + v.companyId + '/billing-cycle', 'POST');
  }

  return <main className="card dashboard">
    <header className="dashboard-header">
      <div><h1>Power Grid</h1><p>Signed in as {user.username}</p></div>
      <button type="button" onClick={onSignOut}>Sign out</button>
    </header>
    <div className="dashboard-header">
      <button type="button" onClick={() => setPage('actions')} aria-current={page === 'actions' ? 'page' : undefined}>Actions</button>
      <button type="button" onClick={() => setPage('view')} aria-current={page === 'view' ? 'page' : undefined}>View company</button>
    </div>
    {page === 'view' ? <CompanyView /> : <>
    {actionMessage && <p className="dashboard-status" role="status">{actionMessage}</p>}

    <section className="dashboard-section">
      <h2>Grid setup</h2>
      <label>Add to the grid
        <select value={setupType} onChange={e => { setSetupType(e.target.value); setActionMessage(''); }}>
          {Object.keys(setupFields).map(type => <option key={type}>{type}</option>)}
        </select>
      </label>
      <form key={setupType} onSubmit={submitSetup}>
        <DashboardFields fields={setupFields[setupType]} />
        <button type="submit" disabled={busy}>{setupType === 'Connect customer' ? 'Connect' : 'Add'}</button>
      </form>
    </section>

    <section className="dashboard-section">
      <h2>Equipment issues</h2>
      <label>Issue action
        <select value={issueAction} onChange={e => { setIssueAction(e.target.value); setActionMessage(''); }}>
          {Object.keys(issueFields).map(action => <option key={action}>{action}</option>)}
        </select>
      </label>
      <form key={issueAction} onSubmit={submitIssue}>
        <DashboardFields fields={issueFields[issueAction]} />
        <button type="submit" disabled={busy}>Submit</button>
      </form>
    </section>

    <section className="dashboard-section">
      <h2>Billing</h2>
      <div className="billing-actions">
        <form onSubmit={submitPower}>
          <DashboardFields fields={powerFields} />
          <button type="submit" disabled={busy}>Request Power</button>
        </form>
        <form onSubmit={submitBilling}>
          <DashboardFields fields={billingFields} />
          <button type="submit" disabled={busy}>End Billing Cycle</button>
        </form>
      </div>
    </section>
    </>}
  </main>;
}

function App() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [creatingAccount, setCreatingAccount] = useState(false);
  const [signedInUser, setSignedInUser] = useState<{ userId: number; username: string } | null>(null);
  const [message, setMessage] = useState('');

  async function handleSubmit(event: SyntheticEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage('');
    if (creatingAccount && password !== confirmPassword) {
      setMessage('Passwords do not match.');
      return;
    }
    try {
      const response = await fetch('http://localhost:8080/api/auth/' + (creatingAccount ? 'register' : 'login'), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      const result = await response.json();
      if (!response.ok) {
        setMessage(result.message ?? 'The request failed.');
      } else if (creatingAccount) {
        setCreatingAccount(false);
        setPassword('');
        setConfirmPassword('');
        setMessage('Account created. You can now sign in.');
      } else {
        setSignedInUser({ userId: result.userId, username: result.username });
        setPassword('');
      }
    } catch {
      setMessage('Could not reach the backend.');
    }
  }

  if (signedInUser) return <Dashboard user={signedInUser} onSignOut={() => setSignedInUser(null)} />;

  return <main className="card">
    <h1>Power Grid</h1>
    <p>{creatingAccount ? 'Create an account' : 'Sign in'}</p>
    <form onSubmit={handleSubmit}>
      <label htmlFor="username">Username</label>
      <input id="username" value={username} onChange={e => setUsername(e.target.value)} required />
      <label htmlFor="password">Password</label>
      <input id="password" type="password" value={password} onChange={e => setPassword(e.target.value)} required />
      {creatingAccount && <>
        <label htmlFor="confirm-password">Confirm password</label>
        <input id="confirm-password" type="password" value={confirmPassword} onChange={e => setConfirmPassword(e.target.value)} required />
      </>}
      <button type="submit">{creatingAccount ? 'Create account' : 'Sign in'}</button>
    </form>
    <button className="link-button" type="button" onClick={() => {
      setCreatingAccount(!creatingAccount); setPassword(''); setConfirmPassword(''); setMessage('');
    }}>{creatingAccount ? 'Back to sign in' : 'Create an account'}</button>
    {message && <p role="status">{message}</p>}
  </main>;
}

export default App;
