import type { Favorite, Departure } from '../api/client';
import { getTransportEmoji } from '../utils/transportEmoji';

interface DepartureCardProps {
  favorite: Favorite;
  departures: Departure[];
  onDelete: (id: number) => void;
  isLoading?: boolean;
}

export function DepartureCard({ favorite, departures, onDelete, isLoading }: DepartureCardProps) {
  const transportMode = departures[0]?.transportMode;
  const emoji = getTransportEmoji(transportMode);

  return (
    <div className="departure-card">
      <div className="departure-card-header">
        <div className="departure-info">
          <h3>{favorite.siteName}</h3>
          <p className="line-info">
            <span className="transport-emoji">{emoji}</span>
            <span className="line-number">{favorite.lineDesignation}</span>
            <span className="direction">{favorite.direction}</span>
          </p>
        </div>
        <button
          className="delete-button"
          onClick={() => onDelete(favorite.id)}
          aria-label="Delete favorite"
        >
          &times;
        </button>
      </div>

      <div className="departure-times">
        {isLoading ? (
          <p className="loading">Loading...</p>
        ) : departures.length === 0 ? (
          <p className="no-departures">No departures</p>
        ) : (
          <ul>
            {departures.slice(0, 3).map((departure, index) => (
              <li key={index} className="departure-time">
                <span className="display">{departure.display}</span>
                {departure.expected !== departure.scheduled && (
                  <span className="delayed">(scheduled {departure.scheduled})</span>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
