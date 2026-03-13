import { UserLoginForm } from '../components/UserLoginForm';
import './LoginPage.css';

export const LoginPage = () => {
  return (
    <div className="login-page-wrapper">
      <div className="login-card">
        {/* LEFT PANEL */}
        <div className="login-left">
          {/* LOGO */}
          <div className="login-left-logo">
            Forum<span className="logo-dot">.</span>io
          </div>

          <div className="login-left-body">
            <span className="left-label">✦ Chào mừng trở lại</span>
            <h1 className="login-left-headline">
              Nơi ý tưởng<br />được <span className="login-highlight">chia sẻ</span>
            </h1>
            <p className="login-left-desc">
              Hàng nghìn developer đang thảo luận ngay lúc này. Tham gia ngay.
            </p>

            {/* STATS CARD */}
            <div className="login-stats-card">
              <div className="stat-item">
                <span className="stat-icon">🧑‍💻</span>
                <span className="stat-number">12k+</span>
                <span className="stat-label">Thành viên</span>
              </div>
              <div className="stat-divider" />
              <div className="stat-item">
                <span className="stat-icon">💬</span>
                <span className="stat-number">340+</span>
                <span className="stat-label">Chủ đề / ngày</span>
              </div>
              <div className="stat-divider" />
              <div className="stat-item">
                <span className="stat-icon">⭐</span>
                <span className="stat-number">98%</span>
                <span className="stat-label">Hài lòng</span>
              </div>
            </div>
          </div>

          {/* BOTTOM QUOTE */}
          <div className="login-left-quote">
            <span className="quote-mark">"</span>
            Code, connect, create — cùng nhau phát triển.
          </div>
        </div>

        {/* RIGHT PANEL */}
        <div className="login-right">
          <UserLoginForm />
        </div>
      </div>
    </div>
  );
};
