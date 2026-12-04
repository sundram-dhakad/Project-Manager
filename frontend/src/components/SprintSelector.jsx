import { useState, useEffect, useCallback } from 'react';
import { sprintApi } from '../api/client';

export default function SprintSelector({ selectedSprint, onSelectSprint, onCreateSprint }) {
  const [sprints, setSprints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const loadSprints = useCallback(async () => {
    setError(null);
    try {
      const data = await sprintApi.getAll();
      setSprints(data);
      if (data.length > 0 && !selectedSprint) {
        onSelectSprint(data[0]);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [onSelectSprint, selectedSprint]);

  useEffect(() => {
    loadSprints();
  }, [loadSprints]);

  function handleChange(e) {
    const id = parseInt(e.target.value);
    const sprint = sprints.find((s) => s.id === id);
    if (sprint) onSelectSprint(sprint);
  }

  if (loading) {
    return (
      <div className="sprint-selector">
        <div className="sprint-selector-loading">
          <span className="spinner"></span> Loading sprints...
        </div>
      </div>
    );
  }

  return (
    <div className="sprint-selector">
      <div className="sprint-selector-left">
        <label htmlFor="sprint-select">Sprint</label>
        {error && <div className="form-error" role="alert">{error}</div>}
        {sprints.length > 0 ? (
          <select
            id="sprint-select"
            value={selectedSprint?.id || ''}
            onChange={handleChange}
          >
            {sprints.map((sprint) => (
              <option key={sprint.id} value={sprint.id}>
                {sprint.name}
              </option>
            ))}
          </select>
        ) : (
          <p className="no-sprints">No sprints yet. Create one to get started!</p>
        )}
      </div>

      <button className="btn btn-secondary" onClick={onCreateSprint}>
        <span>+</span> New Sprint
      </button>
    </div>
  );
}
