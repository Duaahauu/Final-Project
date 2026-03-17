import React from 'react';
import { UserOutlined, MessageOutlined, StarOutlined } from '@ant-design/icons';
import { UserLoginForm } from '../components/UserLoginForm';

const bgLeft = `
  radial-gradient(ellipse at 80% 10%, rgba(120, 60, 220, 0.35) 0%, transparent 50%),
  radial-gradient(ellipse at 15% 85%, rgba(80, 20, 160, 0.3) 0%, transparent 55%),
  linear-gradient(160deg, #1a1035 0%, #120d28 55%, #0d0a1e 100%)`;

const bgRight = `
  radial-gradient(ellipse at 20% 80%, rgba(232, 74, 26, 0.14) 0%, transparent 50%),
  radial-gradient(ellipse at 80% 20%, rgba(255, 150, 90, 0.12) 0%, transparent 45%),
  linear-gradient(145deg, #fdeee6 0%, #fce8dc 50%, #fdf2ec 100%)`;

const stats = [
  { icon: <UserOutlined />, number: '12k+', label: 'Thành viên' },
  { icon: <MessageOutlined />, number: '340+', label: 'Chủ đề / ngày' },
  { icon: <StarOutlined />, number: '98%', label: 'Hài lòng' },
];

export const LoginPage = () => (
  <div className="auth-page-wrapper w-screen h-screen overflow-hidden">
    <div
      className="auth-page-grid w-full h-full grid"
      style={{ gridTemplateColumns: '38fr 62fr' }}
    >
      {/* LEFT PANEL */}
      <div
        className="auth-left-panel flex flex-col overflow-hidden px-10 py-11 text-white"
        style={{ background: bgLeft }}
      >
        {/* Logo */}
        <div className="flex-shrink-0 text-xl font-bold tracking-tight">
          Forum<span className="text-[#e84a1a]">.</span>io
        </div>

        {/* Body */}
        <div className="flex flex-1 flex-col justify-center gap-4 py-6">
          <span className="badge-pulse inline-flex w-fit items-center gap-1.5 rounded-full border border-[rgba(232,74,26,0.4)] bg-[rgba(232,74,26,0.15)] px-3.5 py-1.5 text-xs font-semibold text-[#ff7a50]">
            ✦ Chào mừng trở lại
          </span>

          <h1 className="m-0 text-[32px] font-bold leading-tight tracking-tight text-white">
            Nơi ý tưởng<br />
            được{' '}
            <span className="text-[#e84a1a] underline decoration-2 underline-offset-[5px]">
              chia sẻ
            </span>
          </h1>

          <p className="m-0 text-[13px] leading-relaxed text-[#888899]">
            Hàng nghìn developer đang thảo luận ngay lúc này. Tham gia ngay.
          </p>

          {/* Stats card */}
          <div className="flex items-center justify-around rounded-2xl border border-white/10 bg-white/5 p-4">
            {stats.map(({ icon, number, label }, i) => (
              <React.Fragment key={label}>
                {i > 0 && <div className="h-7 w-px bg-white/10" />}
                <div className="flex flex-col items-center gap-1">
                  <span className="text-base leading-none text-white/70">{icon}</span>
                  <span className="text-xl font-extrabold leading-none text-white">{number}</span>
                  <span className="text-center text-[11px] leading-tight text-white/40">{label}</span>
                </div>
              </React.Fragment>
            ))}
          </div>
        </div>

        {/* Quote */}
        <div className="flex-shrink-0 border-t border-white/[0.07] pt-4 text-xs italic leading-relaxed text-white/25">
          <span className="mr-0.5 align-[-3px] text-lg not-italic text-[#e84a1a] opacity-70">"</span>
          Code, connect, create — cùng nhau phát triển.
        </div>
      </div>

      {/* RIGHT PANEL */}
      <div
        className="auth-right-panel flex items-center justify-center overflow-y-auto p-10"
        style={{ background: bgRight }}
      >
        <UserLoginForm />
      </div>
    </div>
  </div>
);
