import { useState, useEffect, useCallback } from 'react';
import { sprintApi } from '../api/client';

export default function SprintProgressBar({ sprintId }) {
  const [progress, setProgress] = useState(null);
  const [strategy, setStrategy] = useState('simple');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const loadProgress = useCallback(async () => {
    if (!sprintId) return;
    setLoading(true);
    setError(null);
    try {
      const data = await sprintApi.getProgress(sprintId, strategy);
      setProgress(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [sprintId, strategy]);

  useEffect(() => {
    loadProgress();
  }, [loadProgress]);

  if (!sprintId) return null;

  return (
    <div className="progress-section">
      <div className="progress-header">
        <h3>Sprint Progress</h3>
        <div className="strategy-toggle">
          <button
            className={`strategy-btn ${strategy === 'simple' ? 'active' : ''}`}
            onClick={() => setStrategy('simple')}
            title="Simple percentage: done tasks / total tasks"
          >
            Simple
          </button>
          <button
            className={`strategy-btn ${strategy === 'weighted' ? 'active' : ''}`}
            onClick={() => setStrategy('weighted')}
            title="Priority weighted: HIGH=3x, MEDIUM=2x, LOW=1x"
          >
            Weighted
          </button>
        </div>
      </div>

      {loading ? (
        <div className="progress-loading">
          <span className="spinner"></span>
        </div>
      ) : error ? (
        <div className="form-error" role="alert">{error}</div>
      ) : progress ? (
        <div className="progress-content">
          <div className="progress-bar-container">
            <div
              className="progress-bar-fill"
              style={{ width: `${Math.min(progress.percentage, 100)}%` }}
            >
              {progress.percentage > 10 && (
                <span className="progress-bar-text">{progress.percentage.toFixed(1)}%</span>
              )}
            </div>
          </div>
          <div className="progress-stats">
            <span className="progress-stat">
              <strong>{progress.completedTasks}</strong> of <strong>{progress.totalTasks}</strong> tasks done
            </span>
            <span className="progress-stat strategy-label">
              {progress.strategyUsed === 'simple' ? '📊 Simple %' : '⚖️ Priority Weighted'}
            </span>
          </div>
        </div>
      ) : null}
    </div>
  );
}
