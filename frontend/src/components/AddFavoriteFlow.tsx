import { useState, useEffect } from 'react';
import { api, type Site, type FavoriteGroup } from '../api/client';
import { StopSearch } from './StopSearch';
import { LineSelector } from './LineSelector';

type Step = 'search' | 'selectLine';

interface AddFavoriteFlowProps {
  onComplete: () => void;
  onCancel: () => void;
  defaultGroupId?: number | 'default' | null;
}

export function AddFavoriteFlow({ onComplete, onCancel, defaultGroupId }: AddFavoriteFlowProps) {
  const [step, setStep] = useState<Step>('search');
  const [selectedSite, setSelectedSite] = useState<Site | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isSaving, setIsSaving] = useState(false);
  const [groups, setGroups] = useState<FavoriteGroup[]>([]);
  const [selectedGroupId, setSelectedGroupId] = useState<number | null>(
    typeof defaultGroupId === 'number' ? defaultGroupId : null
  );

  useEffect(() => {
    loadGroups();
  }, []);

  const loadGroups = async () => {
    try {
      const fetchedGroups = await api.getGroups();
      setGroups(fetchedGroups);
    } catch (error) {
      console.error('Failed to load groups:', error);
    }
  };

  const handleSiteSelect = (site: Site) => {
    setSelectedSite(site);
    setStep('selectLine');
  };

  const handleLineSelect = async (lineDesignation: string, direction: string) => {
    if (!selectedSite) return;

    setIsSaving(true);
    setError(null);

    try {
      await api.addFavorite({
        siteId: selectedSite.siteId,
        siteName: selectedSite.name,
        lineDesignation,
        direction,
        groupId: selectedGroupId,
      });
      onComplete();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save favorite');
      setIsSaving(false);
    }
  };

  const handleBack = () => {
    setStep('search');
    setSelectedSite(null);
    setError(null);
  };

  return (
    <div className="add-favorite-flow">
      <h2>Add Favorite</h2>

      {error && <div className="error-message">{error}</div>}

      <div className="group-select-wrapper">
        <label htmlFor="group-select">Add to group:</label>
        <select
          id="group-select"
          value={selectedGroupId ?? ''}
          onChange={e => setSelectedGroupId(e.target.value ? Number(e.target.value) : null)}
          className="group-select"
        >
          <option value="">My Favorites</option>
          {groups.map(group => (
            <option key={group.id} value={group.id}>
              {group.name}
            </option>
          ))}
        </select>
      </div>

      {step === 'search' && (
        <>
          <StopSearch onSelect={handleSiteSelect} />
          <button onClick={onCancel} className="cancel-button">
            Cancel
          </button>
        </>
      )}

      {step === 'selectLine' && selectedSite && (
        <LineSelector
          site={selectedSite}
          onSelect={handleLineSelect}
          onCancel={handleBack}
        />
      )}

      {isSaving && <div className="saving">Saving...</div>}
    </div>
  );
}
