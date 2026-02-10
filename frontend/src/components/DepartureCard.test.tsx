import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { DepartureCard } from './DepartureCard';
import type { Favorite, Departure } from '../api/client';

describe('DepartureCard', () => {
  const favorite: Favorite = {
    id: 1,
    siteId: 1234,
    siteName: 'Slussen',
    lineDesignation: '176',
    direction: 'Ropsten',
    groupId: null,
  };

  const departures: Departure[] = [
    { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '5 min', scheduled: '10:00', expected: '10:05' },
    { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '15 min', scheduled: '10:10', expected: '10:15' },
    { lineDesignation: '176', transportMode: 'BUS', destination: 'Ropsten', display: '25 min', scheduled: '10:20', expected: '10:25' },
  ];

  it('displays favorite info', () => {
    render(<DepartureCard favorite={favorite} departures={departures} onDelete={vi.fn()} />);

    expect(screen.getByText('Slussen')).toBeInTheDocument();
    expect(screen.getByText(/176/)).toBeInTheDocument();
    expect(screen.getByText(/Ropsten/)).toBeInTheDocument();
  });

  it('displays up to 3 departure times', () => {
    render(<DepartureCard favorite={favorite} departures={departures} onDelete={vi.fn()} />);

    expect(screen.getByText('5 min')).toBeInTheDocument();
    expect(screen.getByText('15 min')).toBeInTheDocument();
    expect(screen.getByText('25 min')).toBeInTheDocument();
  });

  it('displays fewer departures when less than 3 available', () => {
    const fewDepartures = departures.slice(0, 1);
    render(<DepartureCard favorite={favorite} departures={fewDepartures} onDelete={vi.fn()} />);

    expect(screen.getByText('5 min')).toBeInTheDocument();
    expect(screen.queryByText('15 min')).not.toBeInTheDocument();
  });

  it('displays no departures message when empty', () => {
    render(<DepartureCard favorite={favorite} departures={[]} onDelete={vi.fn()} />);

    expect(screen.getByText(/no departures/i)).toBeInTheDocument();
  });

  it('calls onDelete when delete button clicked', async () => {
    const onDelete = vi.fn();
    const user = userEvent.setup();

    render(<DepartureCard favorite={favorite} departures={departures} onDelete={onDelete} />);

    await user.click(screen.getByRole('button', { name: /delete/i }));

    expect(onDelete).toHaveBeenCalledWith(1);
  });

  it('shows loading state when isLoading is true', () => {
    render(<DepartureCard favorite={favorite} departures={[]} onDelete={vi.fn()} isLoading={true} />);

    expect(screen.getByText(/loading/i)).toBeInTheDocument();
  });

  it('displays transport emoji for bus departures', () => {
    render(<DepartureCard favorite={favorite} departures={departures} onDelete={vi.fn()} />);

    expect(screen.getByText('🚌')).toBeInTheDocument();
  });

  it('displays fallback emoji when no departures', () => {
    render(<DepartureCard favorite={favorite} departures={[]} onDelete={vi.fn()} />);

    expect(screen.getByText('🚏')).toBeInTheDocument();
  });

  it('displays metro emoji for metro departures', () => {
    const metroDepartures: Departure[] = [
      { lineDesignation: '14', transportMode: 'METRO', destination: 'Fruängen', display: '2 min', scheduled: '10:00', expected: '10:00' },
    ];
    render(<DepartureCard favorite={favorite} departures={metroDepartures} onDelete={vi.fn()} />);

    expect(screen.getByText('🚇')).toBeInTheDocument();
  });
});
