import { useState, useEffect } from 'react';
import { api, type FavoriteGroup } from '../api/client';

interface GroupSelectorProps {
  selectedGroupId: number | 'default' | null;
  onGroupChange: (groupId: number | 'default' | null) => void;
}

const STORAGE_KEY = 'sl-ticker-selected-group';

export function GroupSelector({ selectedGroupId, onGroupChange }: GroupSelectorProps) {
  const [groups, setGroups] = useState<FavoriteGroup[]>([]);
  const [isCreating, setIsCreating] = useState(false);
  const [newGroupName, setNewGroupName] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editName, setEditName] = useState('');

  useEffect(() => {
    loadGroups();
  }, []);

  useEffect(() => {
    // Persist selected group
    if (selectedGroupId !== null) {
      localStorage.setItem(STORAGE_KEY, String(selectedGroupId));
    }
  }, [selectedGroupId]);

  const loadGroups = async () => {
    try {
      const fetchedGroups = await api.getGroups();
      setGroups(fetchedGroups);

      // Restore saved group selection
      const savedGroup = localStorage.getItem(STORAGE_KEY);
      if (savedGroup) {
        if (savedGroup === 'default') {
          onGroupChange('default');
        } else {
          const groupId = parseInt(savedGroup, 10);
          if (fetchedGroups.some(g => g.id === groupId)) {
            onGroupChange(groupId);
          }
        }
      }
    } catch (error) {
      console.error('Failed to load groups:', error);
    }
  };

  const handleCreateGroup = async () => {
    if (!newGroupName.trim()) return;

    try {
      const group = await api.createGroup(newGroupName.trim());
      setGroups([...groups, group]);
      setNewGroupName('');
      setIsCreating(false);
      onGroupChange(group.id);
    } catch (error) {
      console.error('Failed to create group:', error);
    }
  };

  const handleRenameGroup = async (id: number) => {
    if (!editName.trim()) return;

    try {
      const updated = await api.updateGroup(id, editName.trim());
      setGroups(groups.map(g => g.id === id ? updated : g));
      setEditingId(null);
      setEditName('');
    } catch (error) {
      console.error('Failed to rename group:', error);
    }
  };

  const handleDeleteGroup = async (id: number) => {
    if (!confirm('Delete this group? Favorites will be moved to "My Favorites".')) {
      return;
    }

    try {
      await api.deleteGroup(id);
      setGroups(groups.filter(g => g.id !== id));
      if (selectedGroupId === id) {
        onGroupChange('default');
      }
    } catch (error) {
      console.error('Failed to delete group:', error);
    }
  };

  const startEditing = (group: FavoriteGroup) => {
    setEditingId(group.id);
    setEditName(group.name);
  };

  return (
    <div className="group-selector">
      <div className="group-tabs">
        <button
          className={`group-tab ${selectedGroupId === null ? 'active' : ''}`}
          onClick={() => onGroupChange(null)}
        >
          All
        </button>
        <button
          className={`group-tab ${selectedGroupId === 'default' ? 'active' : ''}`}
          onClick={() => onGroupChange('default')}
        >
          My Favorites
        </button>
        {groups.map(group => (
          <div key={group.id} className="group-tab-wrapper">
            {editingId === group.id ? (
              <input
                type="text"
                value={editName}
                onChange={e => setEditName(e.target.value)}
                onBlur={() => handleRenameGroup(group.id)}
                onKeyDown={e => {
                  if (e.key === 'Enter') handleRenameGroup(group.id);
                  if (e.key === 'Escape') setEditingId(null);
                }}
                autoFocus
                className="group-edit-input"
              />
            ) : (
              <button
                className={`group-tab ${selectedGroupId === group.id ? 'active' : ''}`}
                onClick={() => onGroupChange(group.id)}
                onDoubleClick={() => startEditing(group)}
              >
                {group.name}
              </button>
            )}
            {selectedGroupId === group.id && (
              <button
                className="group-delete-btn"
                onClick={() => handleDeleteGroup(group.id)}
                title="Delete group"
              >
                ×
              </button>
            )}
          </div>
        ))}
        {isCreating ? (
          <div className="group-create-form">
            <input
              type="text"
              value={newGroupName}
              onChange={e => setNewGroupName(e.target.value)}
              onKeyDown={e => {
                if (e.key === 'Enter') handleCreateGroup();
                if (e.key === 'Escape') setIsCreating(false);
              }}
              placeholder="Group name"
              autoFocus
              className="group-create-input"
            />
            <button onClick={handleCreateGroup} className="group-create-save">
              Add
            </button>
            <button onClick={() => setIsCreating(false)} className="group-create-cancel">
              Cancel
            </button>
          </div>
        ) : (
          <button className="group-add-btn" onClick={() => setIsCreating(true)}>
            + Add Group
          </button>
        )}
      </div>
    </div>
  );
}

export function getStoredGroupId(): number | 'default' | null {
  const saved = localStorage.getItem(STORAGE_KEY);
  if (!saved) return null;
  if (saved === 'default') return 'default';
  return parseInt(saved, 10);
}
