import { Routes, Route, Navigate } from 'react-router-dom';
import { AuthLayout } from '../layout/AuthLayout';
import { LoginPage } from '../features/auth/pages/LoginPage';
import { RegisterPage } from '../features/auth/pages/RegisterPage'; // Import trang mới

export const AppRoutes = () => {
  return (
    <Routes>
      {/* Group các trang dùng chung Layout Auth (có cái hình nền dev Việt Nam bên trái) */}
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      {/* Điều hướng mặc định nếu gõ sai link hoặc vào trang chủ mà chưa login */}
      <Route path="/" element={<Navigate to="/login" />} />
    </Routes>
  );
};