import { useState, type SyntheticEvent } from 'react';
import './App.css';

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
    return (
      <main className="card">
        <h1>Power Grid</h1>
        <p>Welcome, {signedInUser}!</p>
        <p>Simulation dashboard</p>
        <ul>
          <li>Grid</li>
          <li>Customers</li>
          <li>Activity log</li>
          <li>Simulation</li>
        </ul>
        <p>These sections can be connected as backend endpoints are added.</p>
        <button onClick={() => setSignedInUser('')}>Sign out</button>
      </main>
    );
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
