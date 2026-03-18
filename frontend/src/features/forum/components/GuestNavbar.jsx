import { SearchOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

export const GuestNavbar = () => {
  const navigate = useNavigate();
  return (
    <header className="sticky top-0 z-50 border-b border-[#343536] bg-[#1a1a1b]">
      <div className="flex h-14 w-full items-center gap-4 px-6">
        <a href="/" className="flex flex-shrink-0 items-center no-underline">
          <span className="text-base font-bold text-white">Forum<span className="text-[#ff4500]">.</span>io</span>
        </a>

        <div className="flex flex-1 justify-center px-4">
          <div className="relative w-full max-w-[480px]">
            <SearchOutlined className="absolute left-3.5 top-1/2 -translate-y-1/2 text-sm text-[#818384]" />
            <input
              type="text"
              placeholder="Tìm kiếm trong Forum.io"
              className="w-full rounded-full border border-[#343536] bg-[#272729] py-2 pl-10 pr-4 text-sm text-[#d7dadc] outline-none placeholder:text-[#818384] focus:border-[#818384] focus:bg-[#1a1a1b]"
            />
          </div>
        </div>

        <div className="flex flex-shrink-0 items-center gap-2">
          <button
            onClick={() => navigate('/login')}
            className="rounded-full border border-[#ff4500] px-5 py-1.5 text-sm font-bold text-[#ff4500] transition-colors hover:bg-[#ff4500]/10"
          >
            Đăng nhập
          </button>
          <button
            onClick={() => navigate('/register')}
            className="rounded-full bg-[#ff4500] px-5 py-1.5 text-sm font-bold text-white transition-colors hover:bg-[#e03d00]"
          >
            Đăng ký
          </button>
        </div>
      </div>
    </header>
  );
};