import { Routes, Route, Navigate } from 'react-router-dom';

// Import Layout và Page bạn đã tạo
import { AuthLayout } from '../layout/Authlayout';
import { UserLoginPage } from '../features/auth/pages/LoginPage'; // Lưu ý: sửa lại đường dẫn này cho đúng tên file bạn lưu nhé, có thể là UserLoginPage.jsx

export const AppRoutes = () => {
  return (
    <Routes>
      {/* Bọc các trang liên quan đến đăng nhập/đăng ký vào trong AuthLayout */}
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<UserLoginPage />} />
      </Route>

      {/* Điều hướng mặc định: Nếu người dùng gõ link lung tung, tự động đẩy về trang login */}
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
};