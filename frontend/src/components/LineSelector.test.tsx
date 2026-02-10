import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { LineSelector } from './LineSelector';
import { api } from '../api/client';

vi.mock('../api/client', () => ({
  api: {
    getDepartures: vi.fn(),
  },
}));

describe('LineSelector', () => {
  const site = { siteId: 1234, name: 'Slussen' };

  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('fetches and displays unique line/direction combinations', async () => {
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '15 min', scheduled: '10:10', expected: '10:15' },
      { lineDesignation: '4', transportMode: 'TRAM', destination: 'Södra station', display: '3 min', scheduled: '10:02', expected: '10:03' },
    ]);

    render(<LineSelector site={site} onSelect={vi.fn()} onCancel={vi.fn()} />);

    await waitFor(() => {
      expect(screen.getByText('176')).toBeInTheDocument();
      expect(screen.getByText('Ropsten')).toBeInTheDocument();
      expect(screen.getByText('4')).toBeInTheDocument();
      expect(screen.getByText('Södra station')).toBeInTheDocument();
    });
  });

  it('removes duplicate line/direction combinations', async () => {
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '15 min', scheduled: '10:10', expected: '10:15' },
    ]);

    render(<LineSelector site={site} onSelect={vi.fn()} onCancel={vi.fn()} />);

    await waitFor(() => {
      // Only one button for line 176 should exist (duplicates removed)
      const items = screen.getAllByText('176');
      expect(items).toHaveLength(1);
    });
  });

  it('calls onSelect with line and direction when clicked', async () => {
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
    ]);
    const onSelect = vi.fn();
    const user = userEvent.setup();

    render(<LineSelector site={site} onSelect={onSelect} onCancel={vi.fn()} />);

    await waitFor(() => {
      expect(screen.getByText('176')).toBeInTheDocument();
    });

    // Click on the line button (contains both 176 and Ropsten)
    await user.click(screen.getByRole('button', { name: /176/ }));

    expect(onSelect).toHaveBeenCalledWith('176', 'Ropsten');
  });

  it('shows loading state', () => {
    vi.mocked(api.getDepartures).mockImplementation(() => new Promise(() => {}));

    render(<LineSelector site={site} onSelect={vi.fn()} onCancel={vi.fn()} />);

    expect(screen.getByText(/loading/i)).toBeInTheDocument();
  });

  it('shows no lines message when empty', async () => {
    vi.mocked(api.getDepartures).mockResolvedValue([]);

    render(<LineSelector site={site} onSelect={vi.fn()} onCancel={vi.fn()} />);

    await waitFor(() => {
      expect(screen.getByText(/no lines/i)).toBeInTheDocument();
    });
  });

  it('calls onCancel when cancel clicked', async () => {
    vi.mocked(api.getDepartures).mockResolvedValue([]);
    const onCancel = vi.fn();
    const user = userEvent.setup();

    render(<LineSelector site={site} onSelect={vi.fn()} onCancel={onCancel} />);

    // Wait for loading to finish so the cancel button appears
    await waitFor(() => {
      expect(screen.getByText(/no lines/i)).toBeInTheDocument();
    });

    await user.click(screen.getByRole('button', { name: /cancel/i }));

    expect(onCancel).toHaveBeenCalled();
  });

  it('displays transport emoji for each line', async () => {
    vi.mocked(api.getDepartures).mockResolvedValue([
      { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
      { lineDesignation: '14', transportMode: 'METRO', destination: 'Fruängen', display: '2 min', scheduled: '10:00', expected: '10:00' },
    ]);

    render(<LineSelector site={site} onSelect={vi.fn()} onCancel={vi.fn()} />);

    await waitFor(() => {
      expect(screen.getByText('🚌')).toBeInTheDocument();
      expect(screen.getByText('🚇')).toBeInTheDocument();
    });
  });
});
