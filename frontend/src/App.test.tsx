import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import App from './App';
import { api } from './api/client';

vi.mock('./api/client', () => ({
  api: {
    login: vi.fn(),
    logout: vi.fn(),
    register: vi.fn(),
    getFavorites: vi.fn(),
    getDepartures: vi.fn(),
    addFavorite: vi.fn(),
    deleteFavorite: vi.fn(),
    searchSites: vi.fn(),
    getGroups: vi.fn(),
    createGroup: vi.fn(),
  },
}));

describe('App - Full User Flow', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.useFakeTimers({ shouldAdvanceTime: true });
    vi.mocked(api.getGroups).mockResolvedValue([]);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('complete flow: register → add favorite → view departures', async () => {
    // Setup mocks
    vi.mocked(api.register).mockResolvedValue({ id: 1, username: 'testuser' });
    vi.mocked(api.getFavorites).mockResolvedValue([]);
    vi.mocked(api.searchSites).mockResolvedValue([
      { siteId: 1234, name: 'Slussen' },
    ]);
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
    ]);
    vi.mocked(api.addFavorite).mockResolvedValue({
      id: 1,
      siteId: 1234,
      siteName: 'Slussen',
      lineDesignation: '176',
      direction: 'Ropsten',
      groupId: null,
    });

    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<App />);

    // Step 1: Register - click the "Register" link to switch forms
    await user.click(screen.getByRole('button', { name: /^register$/i }));
    await user.type(screen.getByLabelText(/username/i), 'testuser');
    await user.type(screen.getByLabelText(/password/i), 'password123');
    // Click the submit button (which says "Register")
    await user.click(screen.getByRole('button', { name: /^register$/i }));

    // Wait for dashboard
    await waitFor(() => {
      expect(screen.getByText(/no favorites/i)).toBeInTheDocument();
    });

    // Step 2: Add favorite
    await user.click(screen.getByRole('button', { name: /add favorite/i }));

    // Search for stop
    await user.type(screen.getByPlaceholderText(/search/i), 'Slussen');
    await vi.advanceTimersByTimeAsync(300);

    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
    });

    await user.click(screen.getByText('Slussen'));

    // Select line
    await waitFor(() => {
      expect(screen.getByText('176')).toBeInTheDocument();
      expect(screen.getByText('Ropsten')).toBeInTheDocument();
    });

    // Update mock to return the new favorite
    vi.mocked(api.getFavorites).mockResolvedValue([
      { id: 1, siteId: 1234, siteName: 'Slussen', lineDesignation: '176', direction: 'Ropsten', groupId: null },
    ]);

    await user.click(screen.getByRole('button', { name: /176/ }));

    // Step 3: View departures
    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
      expect(screen.getByText('5 min')).toBeInTheDocument();
    });
  });
});
