import { useState } from 'react';
import { taskApi } from '../api/client';

export default function AddTaskForm({ sprintId, onTaskCreated, onCancel }) {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [priority, setPriority] = useState('MEDIUM');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  async function handleSubmit(e) {
    e.preventDefault();
    if (!title.trim()) return;

    setLoading(true);
    setError(null);

    try {
      await taskApi.create({
        sprintId,
        title: title.trim(),
        description: description.trim() || null,
        priority,
      });
      setTitle('');
      setDescription('');
      setPriority('MEDIUM');
      onTaskCreated();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="modal-overlay" onClick={onCancel}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Add New Task</h2>
          <button className="btn-icon btn-close" onClick={onCancel}>✕</button>
        </div>

        {error && <div className="form-error">{error}</div>}

        <form onSubmit={handleSubmit} className="task-form">
          <div className="form-group">
            <label htmlFor="task-title">Title *</label>
            <input
              id="task-title"
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="What needs to be done?"
              required
              autoFocus
              maxLength={200}
            />
          </div>

          <div className="form-group">
            <label htmlFor="task-description">Description</label>
            <textarea
              id="task-description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Add more details (optional)"
              rows={3}
              maxLength={500}
            />
          </div>

          <div className="form-group">
            <label htmlFor="task-priority">Priority</label>
            <div className="priority-select">
              {['LOW', 'MEDIUM', 'HIGH'].map((p) => (
                <button
                  key={p}
                  type="button"
                  className={`priority-option ${priority === p ? 'selected' : ''} priority-${p.toLowerCase()}`}
                  onClick={() => setPriority(p)}
                >
                  {p === 'HIGH' && '🔴'} {p === 'MEDIUM' && '🟡'} {p === 'LOW' && '🟢'} {p}
                </button>
              ))}
            </div>
          </div>

          <div className="modal-actions">
            <button type="button" className="btn btn-ghost" onClick={onCancel}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={loading || !title.trim()}>
              {loading ? (
                <span className="btn-loading">
                  <span className="spinner"></span> Creating...
                </span>
              ) : (
                'Create Task'
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
