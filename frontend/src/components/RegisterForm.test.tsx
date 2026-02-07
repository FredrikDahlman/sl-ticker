import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { RegisterForm } from './RegisterForm';
import { AuthProvider } from '../contexts/AuthContext';
import { api } from '../api/client';

vi.mock('../api/client', () => ({
  api: {
    login: vi.fn(),
    logout: vi.fn(),
    register: vi.fn(),
  },
}));

const renderRegisterForm = (onSuccess = vi.fn()) => {
  return render(
    <AuthProvider>
      <RegisterForm onSuccess={onSuccess} onSwitchToLogin={vi.fn()} />
    </AuthProvider>
  );
};

describe('RegisterForm', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders username and password fields', () => {
    renderRegisterForm();

    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /^register$/i })).toBeInTheDocument();
  });

  it('submits form with username and password', async () => {
    vi.mocked(api.register).mockResolvedValue({ id: 1, username: 'newuser' });
    const onSuccess = vi.fn();
    const user = userEvent.setup();

    renderRegisterForm(onSuccess);

    await user.type(screen.getByLabelText(/username/i), 'newuser');
    await user.type(screen.getByLabelText(/password/i), 'password123');
    await user.click(screen.getByRole('button', { name: /^register$/i }));

    await waitFor(() => {
      expect(api.register).toHaveBeenCalledWith('newuser', 'password123');
      expect(onSuccess).toHaveBeenCalled();
    });
  });

  it('displays error on failed registration', async () => {
    vi.mocked(api.register).mockRejectedValue(new Error('Username already exists'));
    const user = userEvent.setup();

    renderRegisterForm();

    await user.type(screen.getByLabelText(/username/i), 'existinguser');
    await user.type(screen.getByLabelText(/password/i), 'password123');
    await user.click(screen.getByRole('button', { name: /^register$/i }));

    await waitFor(() => {
      expect(screen.getByText(/username already exists/i)).toBeInTheDocument();
    });
  });

  it('displays error for short password', async () => {
    vi.mocked(api.register).mockRejectedValue(new Error('Password must be at least 3 characters'));
    const user = userEvent.setup();

    renderRegisterForm();

    await user.type(screen.getByLabelText(/username/i), 'newuser');
    await user.type(screen.getByLabelText(/password/i), 'ab');
    await user.click(screen.getByRole('button', { name: /^register$/i }));

    await waitFor(() => {
      expect(screen.getByText(/password must be at least/i)).toBeInTheDocument();
    });
  });
});
