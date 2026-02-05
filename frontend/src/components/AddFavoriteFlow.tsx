import { useState } from 'react';
import { api, type Site } from '../api/client';
import { StopSearch } from './StopSearch';
import { LineSelector } from './LineSelector';

type Step = 'search' | 'selectLine';

interface AddFavoriteFlowProps {
  onComplete: () => void;
  onCancel: () => void;
}

export function AddFavoriteFlow({ onComplete, onCancel }: AddFavoriteFlowProps) {
  const [step, setStep] = useState<Step>('search');
  const [selectedSite, setSelectedSite] = useState<Site | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isSaving, setIsSaving] = useState(false);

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
