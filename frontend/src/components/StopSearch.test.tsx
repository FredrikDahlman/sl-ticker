import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { StopSearch } from './StopSearch';
import { api } from '../api/client';

vi.mock('../api/client', () => ({
  api: {
    searchSites: vi.fn(),
  },
}));

describe('StopSearch', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.useFakeTimers({ shouldAdvanceTime: true });
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('renders search input', () => {
    render(<StopSearch onSelect={vi.fn()} />);

    expect(screen.getByPlaceholderText(/search/i)).toBeInTheDocument();
  });

  it('searches after debounce delay', async () => {
    vi.mocked(api.searchSites).mockResolvedValue([
      { siteId: 1, name: 'Slussen' },
    ]);
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<StopSearch onSelect={vi.fn()} />);

    await user.type(screen.getByPlaceholderText(/search/i), 'Slussen');

    // Should not have called yet (debounce)
    expect(api.searchSites).not.toHaveBeenCalled();

    // Advance past debounce
    await vi.advanceTimersByTimeAsync(300);

    await waitFor(() => {
      expect(api.searchSites).toHaveBeenCalledWith('Slussen');
    });
  });

  it('displays search results', async () => {
    vi.mocked(api.searchSites).mockResolvedValue([
      { siteId: 1, name: 'Slussen' },
      { siteId: 2, name: 'T-Centralen' },
    ]);
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<StopSearch onSelect={vi.fn()} />);

    await user.type(screen.getByPlaceholderText(/search/i), 'test');
    await vi.advanceTimersByTimeAsync(300);

    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
      expect(screen.getByText('T-Centralen')).toBeInTheDocument();
    });
  });

  it('calls onSelect when result clicked', async () => {
    vi.mocked(api.searchSites).mockResolvedValue([
      { siteId: 1, name: 'Slussen' },
    ]);
    const onSelect = vi.fn();
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<StopSearch onSelect={onSelect} />);

    await user.type(screen.getByPlaceholderText(/search/i), 'Slussen');
    await vi.advanceTimersByTimeAsync(300);

    await waitFor(() => {
      expect(screen.getByText('Slussen')).toBeInTheDocument();
    });

    await user.click(screen.getByText('Slussen'));

    expect(onSelect).toHaveBeenCalledWith({ siteId: 1, name: 'Slussen' });
  });

  it('shows no results message when empty', async () => {
    vi.mocked(api.searchSites).mockResolvedValue([]);
    const user = userEvent.setup({ advanceTimers: vi.advanceTimersByTime });

    render(<StopSearch onSelect={vi.fn()} />);

    await user.type(screen.getByPlaceholderText(/search/i), 'xyz');
    await vi.advanceTimersByTimeAsync(300);

    await waitFor(() => {
      expect(screen.getByText(/no stops found/i)).toBeInTheDocument();
    });
  });
});
