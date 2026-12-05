import { useState, type SyntheticEvent } from 'react';
import './App.css';

function App() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState('');
  const [creatingAccount, setCreatingAccount] = useState(false);
  const [confirmPassword, setConfirmPassword] = useState('');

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
        setMessage(`Signed in as ${result.username} (${result.role}).`);
      }
    } catch {
      setMessage('Could not reach the backend.');
    }
  }

  return (
    <main className="login-page">
      <form className="login-card" onSubmit={handleSubmit}>
        <h1>Power Grid</h1>
        <p>Sign in to manage the simulation</p>

        <label htmlFor="username">Username</label>
        <input
          id="username"
          value={username}
          onChange={(event) => setUsername(event.target.value)}
          autoComplete="username"
          required
        />

        <label htmlFor="password">Password</label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          autoComplete="current-password"
          required
        />

        {creatingAccount && (
          <>
            <label htmlFor="confirm-password">Confirm password</label>
            <input
              id="confirm-password"
              type="password"
              value={confirmPassword}
              onChange={(event) => setConfirmPassword(event.target.value)}
              autoComplete="new-password"
              required
            />
          </>
        )}

        <button type="submit">
          {creatingAccount ? 'Create account' : 'Sign in'}
        </button>

        <button
          type="button"
          className="switch-form"
          onClick={() => {
            setCreatingAccount(!creatingAccount);
            setPassword('');
            setConfirmPassword('');
            setMessage('');
          }}
        >
          {creatingAccount ? 'Already have an account? Sign in' : 'Create an account'}
        </button>

        <button type="submit">Sign in</button>
        {message && <p role="status">{message}</p>}
      </form>
    </main>
  );
}

export default App;