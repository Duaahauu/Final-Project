import { MessageOutlined, RocketOutlined, LockOutlined } from '@ant-design/icons';
import { UserRegisterForm } from '../components/UserRegisterForm';

const bgLeft = `
  radial-gradient(ellipse at 80% 10%, rgba(120, 60, 220, 0.35) 0%, transparent 50%),
  radial-gradient(ellipse at 15% 85%, rgba(80, 20, 160, 0.3) 0%, transparent 55%),
  linear-gradient(160deg, #1a1035 0%, #120d28 55%, #0d0a1e 100%)`;

const bgRight = `
  radial-gradient(ellipse at 20% 80%, rgba(232, 74, 26, 0.14) 0%, transparent 50%),
  radial-gradient(ellipse at 80% 20%, rgba(255, 150, 90, 0.12) 0%, transparent 45%),
  linear-gradient(145deg, #fdeee6 0%, #fce8dc 50%, #fdf2ec 100%)`;

const features = [
  { icon: <MessageOutlined />, text: 'Thảo luận theo chủ đề' },
  { icon: <RocketOutlined />, text: 'Chia sẻ dự án cá nhân' },
  { icon: <LockOutlined />, text: 'Bảo mật với JWT & bcrypt' },
];

export const RegisterPage = () => (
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
            ✦ Tham gia ngay hôm nay
          </span>

          <h1 className="m-0 text-[30px] font-bold leading-tight tracking-tight text-white">
            Tham gia cộng<br />
            đồng <span className="text-[#e84a1a]">dev</span> Việt Nam
          </h1>

          <p className="m-0 text-[13px] leading-relaxed text-[#888899]">
            Chia sẻ kiến thức, hỏi đáp và kết nối với hàng nghìn lập trình viên.
          </p>

          {/* Features list */}
          <ul className="m-0 mt-1 flex list-none flex-col gap-2.5 p-0">
            {features.map(({ icon, text }) => (
              <li key={text} className="flex items-center gap-3 text-[13px] leading-snug text-white/70">
                <span className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-lg border border-white/10 bg-white/[0.07] text-sm">
                  {icon}
                </span>
                {text}
              </li>
            ))}
          </ul>
        </div>

        {/* Quote */}
        <div className="flex-shrink-0 border-t border-white/[0.07] pt-4 text-xs italic leading-relaxed text-white/25">
          <span className="mr-0.5 align-[-3px] text-lg not-italic text-[#e84a1a] opacity-70">"</span>
          Code, connect, create — cùng nhau phát triển.
        </div>
      </div>

      {/* RIGHT PANEL */}
      <div
        className="auth-right-panel flex items-center justify-center overflow-hidden px-10 py-5"
        style={{ background: bgRight }}
      >
        <UserRegisterForm />
      </div>
    </div>
  </div>
);
