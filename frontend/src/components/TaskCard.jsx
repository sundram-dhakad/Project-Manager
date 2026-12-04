import { useState } from 'react';
import { taskApi } from '../api/client';

const STATUS_FLOW = ['TODO', 'IN_PROGRESS', 'DONE'];
const STATUS_LABELS = {
  TODO: 'To Do',
  IN_PROGRESS: 'In Progress',
  DONE: 'Done',
};

const PRIORITY_CONFIG = {
  HIGH: { label: 'High', className: 'priority-high', icon: '🔴' },
  MEDIUM: { label: 'Medium', className: 'priority-medium', icon: '🟡' },
  LOW: { label: 'Low', className: 'priority-low', icon: '🟢' },
};

export default function TaskCard({ task, onUpdate }) {
  const [showHistory, setShowHistory] = useState(false);
  const [history, setHistory] = useState([]);
  const [loadingHistory, setLoadingHistory] = useState(false);
  const [moving, setMoving] = useState(false);
  const [error, setError] = useState(null);

  const currentIndex = STATUS_FLOW.indexOf(task.status);
  const canMoveForward = currentIndex < STATUS_FLOW.length - 1;
  const canMoveBack = currentIndex > 0;

  async function moveForward() {
    if (!canMoveForward || moving) return;
    setMoving(true);
    setError(null);
    try {
      await taskApi.updateStatus(task.id, STATUS_FLOW[currentIndex + 1]);
      onUpdate();
    } catch (err) {
      setError(err.message);
    } finally {
      setMoving(false);
    }
  }

  async function moveBack() {
    if (!canMoveBack || moving) return;
    setMoving(true);
    setError(null);
    try {
      await taskApi.updateStatus(task.id, STATUS_FLOW[currentIndex - 1]);
      onUpdate();
    } catch (err) {
      setError(err.message);
    } finally {
      setMoving(false);
    }
  }

  async function toggleHistory() {
    if (showHistory) {
      setShowHistory(false);
      return;
    }

    setLoadingHistory(true);
    setError(null);
    try {
      const data = await taskApi.getHistory(task.id);
      setHistory(data);
      setShowHistory(true);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoadingHistory(false);
    }
  }

  async function handleDelete() {
    if (!window.confirm(`Delete task "${task.title}"?`)) return;
    setError(null);
    try {
      await taskApi.delete(task.id);
      onUpdate();
    } catch (err) {
      setError(err.message);
    }
  }

  const priority = PRIORITY_CONFIG[task.priority] || PRIORITY_CONFIG.MEDIUM;

  return (
    <div className={`task-card ${moving ? 'task-card-moving' : ''}`}>
      <div className="task-card-header">
        <span className={`priority-badge ${priority.className}`}>
          {priority.icon} {priority.label}
        </span>
        <button
          className="btn-icon btn-delete"
          onClick={handleDelete}
          title="Delete task"
        >
          ✕
        </button>
      </div>

      <h4 className="task-title">{task.title}</h4>
      {error && <div className="form-error" role="alert">{error}</div>}

      {task.description && (
        <p className="task-description">{task.description}</p>
      )}

      <div className="task-actions">
        <div className="move-buttons">
          {canMoveBack && (
            <button
              className="btn btn-sm btn-outline"
              onClick={moveBack}
              disabled={moving}
              title={`Move to ${STATUS_LABELS[STATUS_FLOW[currentIndex - 1]]}`}
            >
              ← Back
            </button>
          )}
          {canMoveForward && (
            <button
              className="btn btn-sm btn-accent"
              onClick={moveForward}
              disabled={moving}
              title={`Move to ${STATUS_LABELS[STATUS_FLOW[currentIndex + 1]]}`}
            >
              Forward →
            </button>
          )}
        </div>

        <button
          className="btn-icon btn-history"
          onClick={toggleHistory}
          title="View history"
        >
          {loadingHistory ? <span className="spinner-sm"></span> : '📋'}
        </button>
      </div>

      {showHistory && (
        <div className="task-history">
          <h5>Status History</h5>
          {history.length === 0 ? (
            <p className="history-empty">No history yet</p>
          ) : (
            <ul className="history-list">
              {history.map((entry, i) => (
                <li key={i} className="history-entry">
                  <span className="history-transition">
                    {entry.oldStatus ? (
                      <>
                        <span className="status-badge-sm">{STATUS_LABELS[entry.oldStatus] || entry.oldStatus}</span>
                        <span className="history-arrow">→</span>
                        <span className="status-badge-sm">{STATUS_LABELS[entry.newStatus] || entry.newStatus}</span>
                      </>
                    ) : (
                      <>
                        <span className="history-created">Created as</span>
                        <span className="status-badge-sm">{STATUS_LABELS[entry.newStatus] || entry.newStatus}</span>
                      </>
                    )}
                  </span>
                  <span className="history-time">
                    {new Date(entry.changedAt).toLocaleString()}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}
