import { useState } from 'react';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { LoginForm } from './components/LoginForm';
import { RegisterForm } from './components/RegisterForm';
import { Dashboard } from './components/Dashboard';
import { AddFavoriteFlow } from './components/AddFavoriteFlow';
import { getStoredGroupId } from './components/GroupSelector';
import './App.css';

type AuthView = 'login' | 'register';

function AppContent() {
  const { isAuthenticated, user, logout } = useAuth();
  const [authView, setAuthView] = useState<AuthView>('login');
  const [showAddFavorite, setShowAddFavorite] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);
  const [selectedGroupId, setSelectedGroupId] = useState<number | 'default' | null>(
    () => getStoredGroupId()
  );

  const handleAuthSuccess = () => {
    setRefreshKey((k) => k + 1);
  };

  const handleAddComplete = () => {
    setShowAddFavorite(false);
    setRefreshKey((k) => k + 1);
  };

  if (!isAuthenticated) {
    return (
      <div className="auth-container">
        <h1>SL Departure Ticker</h1>
        {authView === 'login' ? (
          <LoginForm
            onSuccess={handleAuthSuccess}
            onSwitchToRegister={() => setAuthView('register')}
          />
        ) : (
          <RegisterForm
            onSuccess={handleAuthSuccess}
            onSwitchToLogin={() => setAuthView('login')}
          />
        )}
      </div>
    );
  }

  return (
    <div className="app">
      <header className="app-header">
        <h1>SL Departure Ticker</h1>
        <div className="header-actions">
          <span className="username">{user?.username}</span>
          <button onClick={logout} className="logout-button">
            Logout
          </button>
        </div>
      </header>

      <main className="app-main">
        {showAddFavorite ? (
          <AddFavoriteFlow
            onComplete={handleAddComplete}
            onCancel={() => setShowAddFavorite(false)}
            defaultGroupId={selectedGroupId}
          />
        ) : (
          <>
            <div className="add-favorite-bar">
              <button
                onClick={() => setShowAddFavorite(true)}
                className="add-favorite-button"
              >
                + Add Favorite
              </button>
            </div>
            <Dashboard
              key={refreshKey}
              selectedGroupId={selectedGroupId}
              onGroupChange={setSelectedGroupId}
            />
          </>
        )}
      </main>
    </div>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default App;
