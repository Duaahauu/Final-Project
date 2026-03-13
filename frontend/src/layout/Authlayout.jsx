import { Outlet } from 'react-router-dom';
import './Authlayout.css'; // Nhúng file CSS để có giao diện đẹp

export const AuthLayout = () => {
  return (
    <div className="auth-layout">
      {/* Phần Header dùng chung (Logo, Tên dự án) */}
      <div className="auth-header">
        <h1 className="auth-title">A-Study-Hub</h1>
        <p className="auth-subtitle">Nền tảng học tập trực tuyến</p>
      </div>

      {/* Outlet chính là nơi React sẽ tự động nhúng cái LoginPage của bạn vào */}
      <Outlet />
      
    </div>
  );
};