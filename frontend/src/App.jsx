import { Routes, Route, Navigate } from 'react-router-dom';
import Layout from './components/Layout';
import HomeFeed from './pages/HomeFeed';
import Search from './pages/Search';
import Trending from './pages/Trending';
import Sources from './pages/Sources';
import Saved from './pages/Saved';
import Profile from './pages/Profile';
import ArticleDetail from './pages/ArticleDetail';
import { useState, useEffect } from 'react';
import LaunchScreen from './pages/LaunchScreen';
import Login from './pages/Login';
import Signup from './pages/Signup';
import ProtectedRoute from './components/ProtectedRoute';
import { useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';

function App() {
  const { user } = useAuth();
  const [showLaunch, setShowLaunch] = useState(true);

  useEffect(() => {
    const timer = setTimeout(() => {
      setShowLaunch(false);
    }, 3000);
    return () => clearTimeout(timer);
  }, []);

  if (showLaunch) return <LaunchScreen />;

  return (
    <ThemeProvider>
      <Routes>
        <Route path="/login" element={!user ? <Login /> : <Navigate to="/" />} />
        <Route path="/signup" element={!user ? <Signup /> : <Navigate to="/" />} />

        {/* Protected Layout Routes */}
        <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
          <Route path="/" element={<HomeFeed />} />
          <Route path="/search" element={<Search />} />
          <Route path="/trending" element={<Trending />} />
          <Route path="/sources" element={<Sources />} />
          <Route path="/saved" element={<Saved />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/articles/:id" element={<ArticleDetail />} />
        </Route>
      </Routes>
    </ThemeProvider>
  );
}

export default App;
