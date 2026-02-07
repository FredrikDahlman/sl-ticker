import { useState, useEffect, useCallback } from 'react';
import { api, type Favorite, type Departure } from '../api/client';
import { DepartureCard } from './DepartureCard';
import { GroupSelector } from './GroupSelector';

interface DashboardProps {
  selectedGroupId: number | 'default' | null;
  onGroupChange: (groupId: number | 'default' | null) => void;
}

interface DepartureData {
  [favoriteId: number]: Departure[];
}

export function Dashboard({ selectedGroupId, onGroupChange }: DashboardProps) {
  const [favorites, setFavorites] = useState<Favorite[]>([]);
  const [departures, setDepartures] = useState<DepartureData>({});
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [loadingDepartures, setLoadingDepartures] = useState<Set<number>>(new Set());

  const fetchFavorites = useCallback(async () => {
    try {
      const data = await api.getFavorites(selectedGroupId ?? undefined);
      setFavorites(data);
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load favorites');
    } finally {
      setIsLoading(false);
    }
  }, [selectedGroupId]);

  const fetchDepartures = useCallback(async (favorite: Favorite) => {
    setLoadingDepartures(prev => new Set(prev).add(favorite.id));
    try {
      const allDepartures = await api.getDepartures(favorite.siteId);
      const filtered = allDepartures.filter(
        d => d.lineDesignation === favorite.lineDesignation && d.destination === favorite.direction
      ).slice(0, 3);
      setDepartures(prev => ({ ...prev, [favorite.id]: filtered }));
    } catch {
      setDepartures(prev => ({ ...prev, [favorite.id]: [] }));
    } finally {
      setLoadingDepartures(prev => {
        const next = new Set(prev);
        next.delete(favorite.id);
        return next;
      });
    }
  }, []);

  const fetchAllDepartures = useCallback(async () => {
    await Promise.all(favorites.map(fetchDepartures));
  }, [favorites, fetchDepartures]);

  useEffect(() => {
    fetchFavorites();
  }, [fetchFavorites]);

  useEffect(() => {
    if (favorites.length > 0) {
      fetchAllDepartures();
    }
  }, [favorites, fetchAllDepartures]);

  const handleDelete = async (id: number) => {
    try {
      await api.deleteFavorite(id);
      setFavorites(prev => prev.filter(f => f.id !== id));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete favorite');
    }
  };

  const handleRefresh = () => {
    fetchAllDepartures();
  };

  if (isLoading) {
    return <div className="dashboard-loading">Loading...</div>;
  }

  if (error) {
    return <div className="dashboard-error">Error: {error}</div>;
  }

  return (
    <div className="dashboard">
      <GroupSelector
        selectedGroupId={selectedGroupId}
        onGroupChange={onGroupChange}
      />
      <div className="dashboard-header">
        <h2>Your Departures</h2>
        <button onClick={handleRefresh} className="refresh-button">
          Refresh
        </button>
      </div>
      {favorites.length === 0 ? (
        <div className="dashboard-empty">
          <p>No favorites in this group. Add some stops to get started!</p>
        </div>
      ) : (
        <div className="favorites-grid">
          {favorites.map(favorite => (
            <DepartureCard
              key={favorite.id}
              favorite={favorite}
              departures={departures[favorite.id] || []}
              onDelete={handleDelete}
              isLoading={loadingDepartures.has(favorite.id)}
            />
          ))}
        </div>
      )}
    </div>
  );
}
