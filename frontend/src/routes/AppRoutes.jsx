import { Routes, Route, Navigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { AuthLayout } from '../layout/Authlayout';
import { LoginPage } from '../features/auth/pages/LoginPage';
import { RegisterPage } from '../features/auth/pages/RegisterPage';
import { ForumPage } from '../features/forum/pages/ForumPage';
import { GuestForumPage } from '../features/forum/pages/GuestForumPage';

const PrivateRoute = ({ children }) => {
  const { isAuthenticated, sessionLoading } = useSelector((state) => state.auth);
  if (sessionLoading) return null; // Chờ check session xong mới quyết định
  return isAuthenticated ? children : <Navigate to="/login" replace />;
};

const PublicRoute = ({ children }) => {
  const { isAuthenticated, sessionLoading } = useSelector((state) => state.auth);
  if (sessionLoading) return null;
  return isAuthenticated ? <Navigate to="/forum" replace /> : children;
};

export const AppRoutes = () => {
  return (
    <Routes>
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<PublicRoute><LoginPage /></PublicRoute>} />
        <Route path="/register" element={<PublicRoute><RegisterPage /></PublicRoute>} />
      </Route>

      <Route
        path="/forum"
        element={
          <PrivateRoute>
            <ForumPage />
          </PrivateRoute>
        }
      />
      <Route path="/" element={<GuestForumPage />} />
    </Routes>
  );
};