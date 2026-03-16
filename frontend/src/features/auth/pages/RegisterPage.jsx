import { UserRegisterForm } from '../components/UserRegisterForm';

const S = {
  wrapper: {
    width: '100vw',
    height: '100vh',
    overflow: 'hidden',
    fontFamily: "'Inter', -apple-system, BlinkMacSystemFont, sans-serif",
  },
  grid: {
    display: 'grid',
    gridTemplateColumns: '38fr 62fr',
    width: '100%',
    height: '100%',
  },
  left: {
    background: `
      radial-gradient(ellipse at 80% 10%, rgba(120, 60, 220, 0.35) 0%, transparent 50%),
      radial-gradient(ellipse at 15% 85%, rgba(80, 20, 160, 0.3) 0%, transparent 55%),
      linear-gradient(160deg, #1a1035 0%, #120d28 55%, #0d0a1e 100%)`,
    color: '#fff',
    padding: '44px 40px',
    display: 'flex',
    flexDirection: 'column',
    overflow: 'hidden',
  },
  logo: { flexShrink: 0, fontSize: 20, fontWeight: 700, color: '#fff', letterSpacing: '-0.2px' },
  logoDot: { color: '#e84a1a' },
  body: { flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'center', gap: 16, padding: '24px 0 8px' },
  label: {
    display: 'inline-flex', alignItems: 'center', gap: 6, width: 'fit-content',
    background: 'rgba(232, 74, 26, 0.15)', border: '1px solid rgba(232, 74, 26, 0.4)',
    color: '#ff7a50', fontSize: 12, fontWeight: 600,
    padding: '6px 14px', borderRadius: 20, animation: 'badge-pulse 3s ease-in-out infinite',
  },
  headline: { fontSize: 30, fontWeight: 700, lineHeight: 1.25, color: '#fff', margin: 0, letterSpacing: '-0.4px' },
  highlight: { color: '#e84a1a' },
  desc: { fontSize: 13, color: '#888899', lineHeight: 1.65, margin: 0 },
  features: { listStyle: 'none', padding: 0, margin: '4px 0 0', display: 'flex', flexDirection: 'column', gap: 10 },
  featureItem: { display: 'flex', alignItems: 'center', gap: 12, fontSize: 13, color: 'rgba(255, 255, 255, 0.7)', lineHeight: 1.4 },
  featureIcon: {
    width: 32, height: 32, background: 'rgba(255, 255, 255, 0.07)',
    border: '1px solid rgba(255, 255, 255, 0.1)', borderRadius: 8,
    display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: 14, flexShrink: 0,
  },
  quote: {
    fontSize: 12, color: 'rgba(255, 255, 255, 0.25)', fontStyle: 'italic', flexShrink: 0,
    borderTop: '1px solid rgba(255, 255, 255, 0.07)', paddingTop: 16, lineHeight: 1.6,
  },
  quoteMark: { fontSize: 18, color: '#e84a1a', fontStyle: 'normal', verticalAlign: '-3px', marginRight: 2, opacity: 0.7 },
  right: {
    background: `
      radial-gradient(ellipse at 20% 80%, rgba(232, 74, 26, 0.14) 0%, transparent 50%),
      radial-gradient(ellipse at 80% 20%, rgba(255, 150, 90, 0.12) 0%, transparent 45%),
      linear-gradient(145deg, #fdeee6 0%, #fce8dc 50%, #fdf2ec 100%)`,
    display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '20px 40px', overflow: 'hidden',
  },
};

export const RegisterPage = () => (
  <div className="auth-page-wrapper" style={S.wrapper}>
    <div className="auth-page-grid" style={S.grid}>
      {/* LEFT PANEL */}
      <div className="auth-left-panel" style={S.left}>
        <div style={S.logo}>
          Forum<span style={S.logoDot}>.</span>io
        </div>

        <div style={S.body}>
          <span style={S.label}>✦ Tham gia ngay hôm nay</span>
          <h1 style={S.headline}>
            Tham gia cộng<br />đồng <span style={S.highlight}>dev</span> Việt Nam
          </h1>
          <p style={S.desc}>
            Chia sẻ kiến thức, hỏi đáp và kết nối với hàng nghìn lập trình viên.
          </p>
          <ul style={S.features}>
            <li style={S.featureItem}><span style={S.featureIcon}>💬</span>Thảo luận theo chủ đề</li>
            <li style={S.featureItem}><span style={S.featureIcon}>🚀</span>Chia sẻ dự án cá nhân</li>
            <li style={S.featureItem}><span style={S.featureIcon}>🔒</span>Bảo mật với JWT &amp; bcrypt</li>
          </ul>
        </div>

        <div style={S.quote}>
          <span style={S.quoteMark}>"</span>
          Code, connect, create — cùng nhau phát triển.
        </div>
      </div>

      {/* RIGHT PANEL */}
      <div className="auth-right-panel" style={S.right}>
        <UserRegisterForm />
      </div>
    </div>
  </div>
);
