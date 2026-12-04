import { useState } from 'react';
import { useAuth } from './context/useAuth';
import LoginForm from './components/LoginForm';
import RegisterForm from './components/RegisterForm';
import SprintSelector from './components/SprintSelector';
import SprintProgressBar from './components/SprintProgressBar';
import KanbanBoard from './components/KanbanBoard';
import AddTaskForm from './components/AddTaskForm';
import CreateSprintForm from './components/CreateSprintForm';

export default function App() {
  const { isAuthenticated, username, logout } = useAuth();
  const [authView, setAuthView] = useState('login');
  const [selectedSprint, setSelectedSprint] = useState(null);
  const [showAddTask, setShowAddTask] = useState(false);
  const [showCreateSprint, setShowCreateSprint] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);

  function refresh() {
    setRefreshKey((k) => k + 1);
  }

  if (!isAuthenticated) {
    return authView === 'login' ? (
      <LoginForm onSwitchToRegister={() => setAuthView('register')} />
    ) : (
      <RegisterForm onSwitchToLogin={() => setAuthView('login')} />
    );
  }

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-left">
          <div className="app-logo">
            <svg width="32" height="32" viewBox="0 0 40 40" fill="none">
              <rect width="40" height="40" rx="10" fill="url(#header-grad)" />
              <path d="M12 14h16v3H12zm0 5h12v3H12zm0 5h8v3H12z" fill="white" opacity="0.9" />
              <defs>
                <linearGradient id="header-grad" x1="0" y1="0" x2="40" y2="40">
                  <stop stopColor="#6366f1" />
                  <stop offset="1" stopColor="#8b5cf6" />
                </linearGradient>
              </defs>
            </svg>
          </div>
          <h1>DevTrack <span className="lite-badge">Lite</span></h1>
        </div>

        <div className="header-right">
          <span className="user-greeting">
            <span className="user-avatar">{username?.[0]?.toUpperCase() || 'U'}</span>
            {username}
          </span>
          <button className="btn btn-ghost btn-sm" onClick={logout}>
            Sign Out
          </button>
        </div>
      </header>

      <main className="app-main">
        <div className="toolbar">
          <SprintSelector
            selectedSprint={selectedSprint}
            onSelectSprint={setSelectedSprint}
            onCreateSprint={() => setShowCreateSprint(true)}
            key={refreshKey}
          />

          {selectedSprint && (
            <button className="btn btn-primary" onClick={() => setShowAddTask(true)}>
              <span>+</span> Add Task
            </button>
          )}
        </div>

        {selectedSprint && (
          <SprintProgressBar sprintId={selectedSprint.id} key={`progress-${selectedSprint.id}-${refreshKey}`} />
        )}

        <KanbanBoard
          sprintId={selectedSprint?.id}
          refreshKey={refreshKey}
        />
      </main>

      {showAddTask && selectedSprint && (
        <AddTaskForm
          sprintId={selectedSprint.id}
          onTaskCreated={() => {
            setShowAddTask(false);
            refresh();
          }}
          onCancel={() => setShowAddTask(false)}
        />
      )}

      {showCreateSprint && (
        <CreateSprintForm
          onSprintCreated={(sprint) => {
            setShowCreateSprint(false);
            setSelectedSprint(sprint);
            refresh();
          }}
          onCancel={() => setShowCreateSprint(false)}
        />
      )}
    </div>
  );
}
