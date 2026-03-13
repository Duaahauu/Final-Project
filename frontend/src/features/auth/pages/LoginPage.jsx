// Bắt buộc phải import component Form mà bạn đã tạo
import { UserLoginForm } from '../components/UserLoginForm';

// Tên export phải khớp với tên bạn đang gọi bên file AppRoutes.jsx
export const UserLoginPage = () => {
  return (
    <div className="login-page-card">
      <h2 className="login-page-title">Đăng nhập hệ thống</h2>
      <p style={{ textAlign: 'center', marginBottom: '24px', color: '#666' }}>
        Chào mừng bạn quay lại với A-Study-Hub
      </p>
      
      {/* Gọi nguyên cái form có email, mật khẩu, nút bấm ra đây */}
      <UserLoginForm />
      
    </div>
  );
};