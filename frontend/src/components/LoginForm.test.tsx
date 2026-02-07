import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { LoginForm } from './LoginForm';
import { AuthProvider } from '../contexts/AuthContext';
import { api } from '../api/client';

vi.mock('../api/client', () => ({
  api: {
    login: vi.fn(),
    logout: vi.fn(),
    register: vi.fn(),
  },
}));

const renderLoginForm = (onSuccess = vi.fn()) => {
  return render(
    <AuthProvider>
      <LoginForm onSuccess={onSuccess} onSwitchToRegister={vi.fn()} />
    </AuthProvider>
  );
};

describe('LoginForm', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders username and password fields', () => {
    renderLoginForm();

    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
  });

  it('submits form with username and password', async () => {
    vi.mocked(api.login).mockResolvedValue({ id: 1, username: 'testuser' });
    const onSuccess = vi.fn();
    const user = userEvent.setup();

    renderLoginForm(onSuccess);

    await user.type(screen.getByLabelText(/username/i), 'testuser');
    await user.type(screen.getByLabelText(/password/i), 'password123');
    await user.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(api.login).toHaveBeenCalledWith('testuser', 'password123');
      expect(onSuccess).toHaveBeenCalled();
    });
  });

  it('displays error on failed login', async () => {
    vi.mocked(api.login).mockRejectedValue(new Error('Invalid credentials'));
    const user = userEvent.setup();

    renderLoginForm();

    await user.type(screen.getByLabelText(/username/i), 'testuser');
    await user.type(screen.getByLabelText(/password/i), 'wrongpassword');
    await user.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(screen.getByText(/invalid credentials/i)).toBeInTheDocument();
    });
  });

  it('disables submit button while loading', async () => {
    vi.mocked(api.login).mockImplementation(() => new Promise(() => {})); // Never resolves
    const user = userEvent.setup();

    renderLoginForm();

    await user.type(screen.getByLabelText(/username/i), 'testuser');
    await user.type(screen.getByLabelText(/password/i), 'password');
    await user.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(screen.getByRole('button', { name: /logging in/i })).toBeDisabled();
    });
  });
});
