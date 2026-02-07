import { useState, useEffect, useRef } from 'react';
import { api, type Site } from '../api/client';

interface StopSearchProps {
  onSelect: (site: Site) => void;
}

export function StopSearch({ onSelect }: StopSearchProps) {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<Site[]>([]);
  const [isSearching, setIsSearching] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    if (debounceRef.current) {
      clearTimeout(debounceRef.current);
    }

    if (!query.trim()) {
      setResults([]);
      setHasSearched(false);
      return;
    }

    debounceRef.current = setTimeout(async () => {
      setIsSearching(true);
      try {
        const sites = await api.searchSites(query);
        setResults(sites);
        setHasSearched(true);
      } catch {
        setResults([]);
      } finally {
        setIsSearching(false);
      }
    }, 300);

    return () => {
      if (debounceRef.current) {
        clearTimeout(debounceRef.current);
      }
    };
  }, [query]);

  const handleSelect = (site: Site) => {
    onSelect(site);
    setQuery('');
    setResults([]);
    setHasSearched(false);
  };

  return (
    <div className="stop-search">
      <input
        type="text"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        placeholder="Search for a stop..."
        className="search-input"
      />

      {isSearching && <div className="searching">Searching...</div>}

      {!isSearching && hasSearched && results.length === 0 && (
        <div className="no-results">No stops found</div>
      )}

      {results.length > 0 && (
        <ul className="search-results">
          {results.map((site) => (
            <li key={site.siteId}>
              <button onClick={() => handleSelect(site)} className="result-item">
                {site.name}
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
