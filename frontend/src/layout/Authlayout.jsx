import { Outlet } from 'react-router-dom';
import './Authlayout.css'; // Nhúng file CSS để có giao diện đẹp

export const AuthLayout = () => {
  return (
    <div className="auth-layout">
      {/* Phần Header dùng chung (Logo, Tên dự án) */}

      {/* Outlet chính là nơi React sẽ tự động nhúng cái LoginPage của bạn vào */}
      <Outlet />
      
    </div>
  );
};