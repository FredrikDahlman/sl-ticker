import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { Dashboard } from './Dashboard';
import { api } from '../api/client';

vi.mock('../api/client', () => ({
  api: {
    getFavorites: vi.fn(),
    getDepartures: vi.fn(),
    deleteFavorite: vi.fn(),
    getGroups: vi.fn(),
  },
}));

const defaultProps = {
  selectedGroupId: null as number | 'default' | null,
  onGroupChange: vi.fn(),
};

describe('Dashboard', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(api.getGroups).mockResolvedValue([]);
  });

  it('displays empty state when no favorites', async () => {
    vi.mocked(api.getFavorites).mockResolvedValue([]);

    render(<Dashboard {...defaultProps} />);

    await waitFor(() => {
      expect(screen.getByText(/no favorites/i)).toBeInTheDocument();
    });
  });

  it('displays favorites with departure times', async () => {
    vi.mocked(api.getFavorites).mockResolvedValue([
      { id: 1, siteId: 1234, siteName: 'Slussen', lineDesignation: '176', direction: 'Ropsten', groupId: null },
    ]);
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
    ]);

    render(<Dashboard {...defaultProps} />);

    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
      expect(screen.getByText('5 min')).toBeInTheDocument();
    });
  });

  it('displays multiple favorites', async () => {
    vi.mocked(api.getFavorites).mockResolvedValue([
      { id: 1, siteId: 1234, siteName: 'Slussen', lineDesignation: '176', direction: 'Ropsten', groupId: null },
      { id: 2, siteId: 5678, siteName: 'T-Centralen', lineDesignation: '14', direction: 'Mörby', groupId: null },
    ]);
    vi.mocked(api.getDepartures).mockResolvedValue([]);

    render(<Dashboard {...defaultProps} />);

    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
      expect(screen.getByText('T-Centralen')).toBeInTheDocument();
    });
  });

  it('shows loading state initially', () => {
    vi.mocked(api.getFavorites).mockImplementation(() => new Promise(() => {}));

    render(<Dashboard {...defaultProps} />);

    expect(screen.getByText(/loading/i)).toBeInTheDocument();
  });

  it('shows error state on API failure', async () => {
    vi.mocked(api.getFavorites).mockRejectedValue(new Error('Network error'));

    render(<Dashboard {...defaultProps} />);

    await waitFor(() => {
      expect(screen.getByText(/error/i)).toBeInTheDocument();
    });
  });
});
