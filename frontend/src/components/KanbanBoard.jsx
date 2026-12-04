import { useState, useEffect, useCallback } from 'react';
import { sprintApi } from '../api/client';
import TaskCard from './TaskCard';

const COLUMNS = [
  { key: 'TODO', label: 'To Do', icon: '📋', color: '#6366f1' },
  { key: 'IN_PROGRESS', label: 'In Progress', icon: '⚡', color: '#f59e0b' },
  { key: 'DONE', label: 'Done', icon: '✅', color: '#10b981' },
];

export default function KanbanBoard({ sprintId, refreshKey }) {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const loadTasks = useCallback(async () => {
    if (!sprintId) {
      setTasks([]);
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const data = await sprintApi.getTasks(sprintId);
      setTasks(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [sprintId]);

  useEffect(() => {
    loadTasks();
  }, [loadTasks, refreshKey]);

  function getTasksForStatus(status) {
    return tasks.filter((t) => t.status === status);
  }

  if (!sprintId) {
    return (
      <div className="kanban-empty">
        <div className="kanban-empty-icon">📊</div>
        <h3>Select a Sprint</h3>
        <p>Choose a sprint from the dropdown above or create a new one to get started.</p>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="kanban-loading">
        <span className="spinner"></span>
        <p>Loading tasks...</p>
      </div>
    );
  }

  return (
    <>
      {error && <div className="form-error" role="alert">{error}</div>}
      <div className="kanban-board">
        {COLUMNS.map((column) => {
          const columnTasks = getTasksForStatus(column.key);
          return (
            <div key={column.key} className="kanban-column">
              <div className="column-header" style={{ borderTopColor: column.color }}>
                <span className="column-icon">{column.icon}</span>
                <h3>{column.label}</h3>
                <span className="column-count">{columnTasks.length}</span>
              </div>

              <div className="column-tasks">
                {columnTasks.length === 0 ? (
                  <div className="column-empty">
                    <p>No tasks</p>
                  </div>
                ) : (
                  columnTasks.map((task) => (
                    <TaskCard key={task.id} task={task} onUpdate={loadTasks} />
                  ))
                )}
              </div>
            </div>
          );
        })}
      </div>
    </>
  );
}
