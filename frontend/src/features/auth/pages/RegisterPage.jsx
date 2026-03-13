import { UserRegisterForm } from '../components/UserRegisterForm';
import './RegisterPage.css';

export const RegisterPage = () => {
  return (
    <div className="register-page-wrapper">
      <div className="register-card">
        {/* LEFT PANEL */}
        <div className="register-left">
          <div className="register-left-logo">
            Forum<span className="register-logo-dot">.</span>io
          </div>

          <div className="register-left-body">
            <span className="register-left-label">✦ Tham gia ngay hôm nay</span>
            <h1 className="register-left-headline">
              Tham gia cộng<br />đồng <span className="register-highlight">dev</span> Việt Nam
            </h1>
            <p className="register-left-desc">
              Chia sẻ kiến thức, hỏi đáp và kết nối với hàng nghìn lập trình viên.
            </p>
            <ul className="register-left-features">
              <li><span className="register-feature-icon">💬</span>Thảo luận theo chủ đề</li>
              <li><span className="register-feature-icon">🚀</span>Chia sẻ dự án cá nhân</li>
              <li><span className="register-feature-icon">🔒</span>Bảo mật với JWT &amp; bcrypt</li>
            </ul>
          </div>

          <div className="register-left-quote">
            <span className="register-quote-mark">"</span>
            Code, connect, create — cùng nhau phát triển.
          </div>
        </div>

        {/* RIGHT PANEL */}
        <div className="register-right">
          <UserRegisterForm />
        </div>
      </div>
    </div>
  );
};
