import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AddFavoriteFlow } from './AddFavoriteFlow';
import { api } from '../api/client';

vi.mock('../api/client', () => ({
  api: {
    searchSites: vi.fn(),
    getDepartures: vi.fn(),
    addFavorite: vi.fn(),
    getGroups: vi.fn(),
  },
}));

describe('AddFavoriteFlow', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.useFakeTimers({ shouldAdvanceTime: true });
    vi.mocked(api.getGroups).mockResolvedValue([]);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('starts with search step', () => {
    render(<AddFavoriteFlow onComplete={vi.fn()} onCancel={vi.fn()} />);

    expect(screen.getByPlaceholderText(/search/i)).toBeInTheDocument();
  });

  it('moves to line selection after selecting stop', async () => {
    vi.mocked(api.searchSites).mockResolvedValue([
      { siteId: 1234, name: 'Slussen' },
    ]);
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
    ]);
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<AddFavoriteFlow onComplete={vi.fn()} onCancel={vi.fn()} />);

    await user.type(screen.getByPlaceholderText(/search/i), 'Slussen');
    await vi.advanceTimersByTimeAsync(300);

    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
    });

    await user.click(screen.getByText('Slussen'));

    await waitFor(() => {
      expect(screen.getByText(/select line/i)).toBeInTheDocument();
    });
  });

  it('saves favorite and calls onComplete', async () => {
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
    const onComplete = vi.fn();
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<AddFavoriteFlow onComplete={onComplete} onCancel={vi.fn()} />);

    // Search and select stop
    await user.type(screen.getByPlaceholderText(/search/i), 'Slussen');
    await vi.advanceTimersByTimeAsync(300);
    await waitFor(() => expect(screen.getByText('Slussen')).toBeInTheDocument());
    await user.click(screen.getByText('Slussen'));

    // Select line
    await waitFor(() => {
      expect(screen.getByText('176')).toBeInTheDocument();
      expect(screen.getByText('Ropsten')).toBeInTheDocument();
    });
    await user.click(screen.getByRole('button', { name: /176/ }));

    await waitFor(() => {
      expect(api.addFavorite).toHaveBeenCalledWith({
        siteId: 1234,
        siteName: 'Slussen',
        lineDesignation: '176',
        direction: 'Ropsten',
        groupId: null,
      });
      expect(onComplete).toHaveBeenCalled();
    });
  });

  it('calls onCancel when cancelled', async () => {
    const onCancel = vi.fn();
    const user = userEvent.setup();

    render(<AddFavoriteFlow onComplete={vi.fn()} onCancel={onCancel} />);

    await user.click(screen.getByRole('button', { name: /cancel/i }));

    expect(onCancel).toHaveBeenCalled();
  });
});
