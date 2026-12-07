import { useState, type SyntheticEvent } from 'react';
import './App.css';

const setupFields: Record<string, string[]> = {
  Company: ['Company name', 'Short name', 'Standard rate'],
  Plant: ['Company ID', 'Plant ID', 'X coordinate', 'Y coordinate', 'Build cost', 'Generation cost per kWh'],
  Substation: ['Plant ID', 'Substation ID', 'X coordinate', 'Y coordinate', 'Build cost', 'Maintenance cost'],
  Transformer: ['Substation ID', 'Transformer ID', 'X coordinate', 'Y coordinate', 'Install cost', 'Maintenance cost'],
  Customer: ['Company ID', 'Account number', 'Name', 'Customer type', 'X coordinate', 'Y coordinate', 'Custom rate (optional)'],
  Employee: ['Company ID', 'Employee ID', 'Name', 'Start date', 'Hourly wage'],
  'Connect customer': ['Account number', 'Transformer ID'],
};

const issueFields: Record<string, string[]> = {
  'Create Issue': ['Company ID', 'Issue ID', 'Equipment type', 'Equipment ID', 'Hours required', 'Material cost'],
  'Dispatch Employee': ['Issue ID', 'Employee ID'],
  'Resolve Issue': ['Issue ID'],
};

const textFields = new Set(['Company name', 'Short name', 'Name', 'Customer type']);
const equipmentTypes = ['POWER_PLANT', 'SUBSTATION', 'TRANSFORMER'];

function DashboardFields({ labels }: { labels: string[] }) {
  return (
    <div className="dashboard-fields">
      {labels.map(label => (
        <label key={label}>
          {label}
          {label === 'Equipment type' ? (
            <select defaultValue="">
              <option value="" disabled>Select equipment type</option>
              {equipmentTypes.map(type => <option key={type}>{type}</option>)}
            </select>
          ) : (
            <input
              type={label === 'Start date' ? 'date' : textFields.has(label) ? 'text' : 'number'}
              step={label.includes('cost') || label.includes('rate') || label === 'Hourly wage' || label === 'Requested kWh' || label === 'Hours required' ? 'any' : undefined}
            />
          )}
        </label>
      ))}
    </div>
  );
}

function Dashboard({ username, onSignOut }: { username: string; onSignOut: () => void }) {
  const [setupType, setSetupType] = useState('Company');
  const [issueAction, setIssueAction] = useState('Create Issue');

  const [actionMessage, setActionMessage] = useState('');

  async function createCompany(event: SyntheticEvent<HTMLFormElement>) {
    event.preventDefault();

    const form = event.currentTarget;
    const fields = new FormData(form);
    setActionMessage('Creating company...');

    try {
      const response = await fetch('http://localhost:8080/api/companies', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          longName: fields.get('longName'),
          shortName: fields.get('shortName'),
          rate: Number(fields.get('rate')),
        }),
      });

      const result = await response.json();

      if (!response.ok) {
        setActionMessage(result.message ?? 'Could not create company.');
        return;
      }

      setActionMessage(
        `Created ${result.longName} (ID ${result.companyId}).`
      );
      form.reset();
    } catch {
      setActionMessage('Could not reach the backend.');
    }
  }


  return (
    <main className="card dashboard">
      <header className="dashboard-header">
        <div>
          <h1>Power Grid</h1>
          <p>Signed in as {username}</p>
        </div>
        <button type="button" onClick={onSignOut}>Sign out</button>
      </header>
      {actionMessage && (
        <p className="dashboard-status" role="status">{actionMessage}</p>
      )}

      <section className="dashboard-section">
        <h2>Grid setup</h2>
        <label>
          Add to the grid
          <select value={setupType} onChange={event => setSetupType(event.target.value)}>
            {Object.keys(setupFields).map(type => <option key={type}>{type}</option>)}
          </select>
        </label>
        {setupType === 'Company' ? (
          <form onSubmit={createCompany}>
            <div className="dashboard-fields">
              <label>
                Company name
                <input name="longName" required />
              </label>

              <label>
                Short name
                <input name="shortName" required />
              </label>

              <label>
                Standard rate
                <input
                  name="rate"
                  type="number"
                  min="0"
                  step="any"
                  required
                />
              </label>
            </div>

            <button type="submit">Add company</button>
          </form>
        ) : (
          <>
        <DashboardFields key={setupType} labels={setupFields[setupType]} />
        <button type="button" disabled>{setupType === 'Connect customer' ? 'Connect' : 'Add'}</button>
        </>
        )}
      </section>

      <section className="dashboard-section">
        <h2>Equipment issues</h2>
        <label>
          Issue action
          <select value={issueAction} onChange={event => setIssueAction(event.target.value)}>
            {Object.keys(issueFields).map(action => <option key={action}>{action}</option>)}
          </select>
        </label>
        <DashboardFields key={issueAction} labels={issueFields[issueAction]} />
        <button type="button" disabled>Submit</button>
      </section>

      <section className="dashboard-section">
        <h2>Billing</h2>
        <div className="billing-actions">
          <div>
            <DashboardFields labels={['Account number', 'Requested kWh']} />
            <button type="button" disabled>Request Power</button>
          </div>
          <div>
            <DashboardFields labels={['Company ID']} />
            <button type="button" disabled>End Billing Cycle</button>
          </div>
        </div>
      </section>
    </main>
  );
}

function App() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState('');
  const [creatingAccount, setCreatingAccount] = useState(false);
  const [confirmPassword, setConfirmPassword] = useState('');
  const [signedInUser, setSignedInUser] = useState('');
  
  async function handleSubmit(event: SyntheticEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage('');
    if (creatingAccount && password !== confirmPassword) {
      setMessage('Passwords do not match.');
      return;
    }

    const action = creatingAccount ? 'register' : 'login';

    try {
      const response = await fetch(`http://localhost:8080/api/auth/${action}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });

      const result = await response.json();

      if (!response.ok) {
        setMessage(result.message ?? 'The request failed.');
        return;
      }

      if (creatingAccount) {
        setCreatingAccount(false);
        setPassword('');
        setConfirmPassword('');
        setMessage('Account created. You can now sign in.');
      } else {
        setSignedInUser(result.username);
        setMessage(`Signed in as ${result.username} (${result.role}).`);
      }
    } catch {
      setMessage('Could not reach the backend.');
    }
  }
  if (signedInUser) {
    return <Dashboard username={signedInUser} onSignOut={() => setSignedInUser('')} />;
  }

  return (
    <main className="card">
      <h1>Power Grid</h1>
      <p>{creatingAccount ? 'Create an account' : 'Sign in'}</p>
      <form onSubmit={handleSubmit}>
        <label htmlFor="username">Username</label>
        <input id="username" value={username} onChange={event => setUsername(event.target.value)} required />

        <label htmlFor="password">Password</label>
        <input id="password" type="password" value={password}
          onChange={event => setPassword(event.target.value)} required />

        {creatingAccount && (
          <>
            <label htmlFor="confirm-password">Confirm password</label>
            <input id="confirm-password" type="password" value={confirmPassword}
              onChange={event => setConfirmPassword(event.target.value)} required />
          </>
        )}

        <button type="submit">{creatingAccount ? 'Create account' : 'Sign in'}</button>
      </form>
      <button className="link-button" type="button" onClick={() => {
        setCreatingAccount(!creatingAccount);
        setPassword('');
        setConfirmPassword('');
        setMessage('');
      }}>
        {creatingAccount ? 'Back to sign in' : 'Create an account'}
      </button>
      {message && <p role="status">{message}</p>}
    </main>
  );
}

export default App;
