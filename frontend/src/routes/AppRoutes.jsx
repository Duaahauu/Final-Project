import { Routes, Route, Navigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { Spin } from 'antd';
import { AuthLayout } from '../layout/Authlayout';
import { LoginPage } from '../features/auth/pages/LoginPage';
import { RegisterPage } from '../features/auth/pages/RegisterPage';
import { ForumPage } from '../features/forum/pages/ForumPage';
import { GuestForumPage } from '../features/forum/pages/GuestForumPage';

const Loading = () => (
  <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh' }}>
    <Spin size="large" />
  </div>
);

const PrivateRoute = ({ children }) => {
  const { isAuthenticated, sessionLoading } = useSelector((state) => state.auth);
  if (sessionLoading) return <Loading />;
  return isAuthenticated ? children : <Navigate to="/login" replace />;
};

const PublicRoute = ({ children }) => {
  const { isAuthenticated, sessionLoading } = useSelector((state) => state.auth);
  if (sessionLoading) return <Loading />;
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