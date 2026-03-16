import { Routes, Route } from 'react-router-dom';
import { AuthLayout } from '../layout/AuthLayout';
import { LoginPage } from '../features/auth/pages/LoginPage';
import { RegisterPage } from '../features/auth/pages/RegisterPage';
import { ForumPage } from '../features/auth/pages/ForumPage';
import { GuestForumPage } from '../features/auth/pages/GuestForumPage';

export const AppRoutes = () => {
  return (
    <Routes>
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      <Route path="/forum" element={<ForumPage />} />
      <Route path="/" element={<GuestForumPage />} />
    </Routes>
  );
};