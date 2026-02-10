import { useState, useEffect } from 'react';
import { api, type Site, type Departure } from '../api/client';
import { getTransportEmoji } from '../utils/transportEmoji';

interface LineSelectorProps {
  site: Site;
  onSelect: (lineDesignation: string, direction: string) => void;
  onCancel: () => void;
}

interface LineOption {
  lineDesignation: string;
  direction: string;
  transportMode: string;
}

export function LineSelector({ site, onSelect, onCancel }: LineSelectorProps) {
  const [lines, setLines] = useState<LineOption[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchLines = async () => {
      try {
        const departures = await api.getDepartures(site.siteId);
        const uniqueLines = getUniqueLines(departures);
        setLines(uniqueLines);
      } catch {
        setLines([]);
      } finally {
        setIsLoading(false);
      }
    };

    fetchLines();
  }, [site.siteId]);

  const getUniqueLines = (departures: Departure[]): LineOption[] => {
    const seen = new Set<string>();
    const unique: LineOption[] = [];

    for (const dep of departures) {
      const key = `${dep.lineDesignation}-${dep.destination}`;
      if (!seen.has(key)) {
        seen.add(key);
        unique.push({
          lineDesignation: dep.lineDesignation,
          direction: dep.destination,
          transportMode: dep.transportMode,
        });
      }
    }

    return unique.sort((a, b) => a.lineDesignation.localeCompare(b.lineDesignation, undefined, { numeric: true }));
  };

  if (isLoading) {
    return (
      <div className="line-selector">
        <h3>Select line at {site.name}</h3>
        <p className="loading">Loading lines...</p>
      </div>
    );
  }

  return (
    <div className="line-selector">
      <h3>Select line at {site.name}</h3>

      {lines.length === 0 ? (
        <p className="no-lines">No lines available at this stop</p>
      ) : (
        <ul className="line-list">
          {lines.map((line) => (
            <li key={`${line.lineDesignation}-${line.direction}`}>
              <button
                onClick={() => onSelect(line.lineDesignation, line.direction)}
                className="line-item"
              >
                <span className="transport-emoji">{getTransportEmoji(line.transportMode)}</span>
                <span className="line-number">{line.lineDesignation}</span>
                <span className="line-direction">{line.direction}</span>
              </button>
            </li>
          ))}
        </ul>
      )}

      <button onClick={onCancel} className="cancel-button">
        Cancel
      </button>
    </div>
  );
}
