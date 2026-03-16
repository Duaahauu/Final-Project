import { UserLoginForm } from '../components/UserLoginForm';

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
  logo: {
    flexShrink: 0,
    fontSize: 20,
    fontWeight: 700,
    color: '#fff',
    letterSpacing: '-0.2px',
  },
  logoDot: { color: '#e84a1a' },
  body: {
    flex: 1,
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'center',
    gap: 16,
    padding: '24px 0 8px',
  },
  label: {
    display: 'inline-flex',
    alignItems: 'center',
    gap: 6,
    width: 'fit-content',
    background: 'rgba(232, 74, 26, 0.15)',
    border: '1px solid rgba(232, 74, 26, 0.4)',
    color: '#ff7a50',
    fontSize: 12,
    fontWeight: 600,
    letterSpacing: '0.3px',
    padding: '6px 14px',
    borderRadius: 20,
    animation: 'badge-pulse 3s ease-in-out infinite',
  },
  headline: {
    fontSize: 32,
    fontWeight: 700,
    lineHeight: 1.25,
    color: '#fff',
    margin: 0,
    letterSpacing: '-0.5px',
  },
  highlight: {
    color: '#e84a1a',
    textDecoration: 'underline',
    textDecorationThickness: '2px',
    textUnderlineOffset: '5px',
  },
  desc: {
    fontSize: 13,
    lineHeight: 1.65,
    color: '#888899',
    margin: 0,
  },
  statsCard: {
    background: 'rgba(255, 255, 255, 0.05)',
    border: '1px solid rgba(255, 255, 255, 0.09)',
    borderRadius: 14,
    padding: 16,
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-around',
  },
  statItem: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    gap: 3,
  },
  statIcon: { fontSize: 16, lineHeight: 1 },
  statNumber: { fontSize: 20, fontWeight: 800, color: '#fff', lineHeight: 1 },
  statLabel: {
    fontSize: 11,
    color: 'rgba(255, 255, 255, 0.4)',
    textAlign: 'center',
    lineHeight: 1.3,
  },
  statDivider: { width: 1, height: 30, background: 'rgba(255, 255, 255, 0.1)' },
  quote: {
    fontSize: 12,
    color: 'rgba(255, 255, 255, 0.25)',
    fontStyle: 'italic',
    flexShrink: 0,
    borderTop: '1px solid rgba(255, 255, 255, 0.07)',
    paddingTop: 16,
    lineHeight: 1.6,
  },
  quoteMark: {
    fontSize: 18,
    color: '#e84a1a',
    fontStyle: 'normal',
    verticalAlign: '-3px',
    marginRight: 2,
    opacity: 0.7,
  },
  right: {
    background: `
      radial-gradient(ellipse at 20% 80%, rgba(232, 74, 26, 0.14) 0%, transparent 50%),
      radial-gradient(ellipse at 80% 20%, rgba(255, 150, 90, 0.12) 0%, transparent 45%),
      linear-gradient(145deg, #fdeee6 0%, #fce8dc 50%, #fdf2ec 100%)`,
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 40,
    overflowY: 'auto',
  },
};

export const LoginPage = () => (
  <div className="auth-page-wrapper" style={S.wrapper}>
    <div className="auth-page-grid" style={S.grid}>
      {/* LEFT PANEL */}
      <div className="auth-left-panel" style={S.left}>
        <div style={S.logo}>
          Forum<span style={S.logoDot}>.</span>io
        </div>

        <div style={S.body}>
          <span style={S.label}>✦ Chào mừng trở lại</span>
          <h1 style={S.headline}>
            Nơi ý tưởng<br />được <span style={S.highlight}>chia sẻ</span>
          </h1>
          <p style={S.desc}>
            Hàng nghìn developer đang thảo luận ngay lúc này. Tham gia ngay.
          </p>

          <div style={S.statsCard}>
            <div style={S.statItem}>
              <span style={S.statIcon}>🧑‍💻</span>
              <span style={S.statNumber}>12k+</span>
              <span style={S.statLabel}>Thành viên</span>
            </div>
            <div style={S.statDivider} />
            <div style={S.statItem}>
              <span style={S.statIcon}>💬</span>
              <span style={S.statNumber}>340+</span>
              <span style={S.statLabel}>Chủ đề / ngày</span>
            </div>
            <div style={S.statDivider} />
            <div style={S.statItem}>
              <span style={S.statIcon}>⭐</span>
              <span style={S.statNumber}>98%</span>
              <span style={S.statLabel}>Hài lòng</span>
            </div>
          </div>
        </div>

        <div style={S.quote}>
          <span style={S.quoteMark}>"</span>
          Code, connect, create — cùng nhau phát triển.
        </div>
      </div>

      {/* RIGHT PANEL */}
      <div className="auth-right-panel" style={S.right}>
        <UserLoginForm />
      </div>
    </div>
  </div>
);
