import { useState, useRef, useEffect } from 'react';
import {
  SearchOutlined, PlusOutlined, BellOutlined, MessageOutlined,
  UserOutlined, SettingOutlined, LogoutOutlined,
} from '@ant-design/icons';

const USER_MENU = [
  { icon: <UserOutlined />,   label: 'Trang cá nhân', color: 'text-[#d7dadc]' },
  { icon: <SettingOutlined />, label: 'Cài đặt',       color: 'text-[#d7dadc]' },
  { divider: true },
  { icon: <LogoutOutlined />, label: 'Đăng xuất',      color: 'text-red-400' },
];

export const Navbar = ({ onCreatePost, onLogout }) => {
  const [showUserMenu, setShowUserMenu] = useState(false);
  const menuRef = useRef(null);

  useEffect(() => {
    const handler = (e) => {
      if (menuRef.current && !menuRef.current.contains(e.target)) setShowUserMenu(false);
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  return (
    <header className="sticky top-0 z-50 border-b border-[#343536] bg-[#1a1a1b]">
      <div className="flex h-14 w-full items-center gap-4 px-6">
        <a href="/forum" className="flex flex-shrink-0 items-center no-underline">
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
            onClick={onCreatePost}
            className="flex items-center gap-1.5 rounded-full bg-[#ff4500] px-4 py-2 text-sm font-bold text-white transition-colors hover:bg-[#e03d00]"
          >
            <PlusOutlined /> Tạo bài viết
          </button>

          <button className="flex h-9 w-9 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white">
            <MessageOutlined className="text-base" />
          </button>

          <button className="relative flex h-9 w-9 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white">
            <BellOutlined className="text-base" />
            <span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-[#ff4500]" />
          </button>

          <div className="relative" ref={menuRef}>
            <button
              onClick={() => setShowUserMenu(v => !v)}
              className="flex h-9 w-9 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white"
            >
              <UserOutlined className="text-base" />
            </button>

            {showUserMenu && (
              <div className="absolute right-0 top-full z-50 mt-2 w-56 overflow-hidden rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
                <div className="flex items-center gap-3 border-b border-[#343536] px-4 py-3">
                  <div className="flex h-9 w-9 items-center justify-center rounded-full bg-orange-500 text-sm font-bold text-white">
                    MT
                  </div>
                  <div>
                    <p className="m-0 text-sm font-bold text-white">u/minhtuan99</p>
                    <p className="m-0 text-xs text-[#818384]">12.4k karma</p>
                  </div>
                </div>
                <div className="py-1">
                  {USER_MENU.map((item, i) =>
                    item.divider ? (
                      <div key={i} className="my-1 border-t border-[#343536]" />
                    ) : (
                      <button
                        key={item.label}
                        onClick={() => item.label === 'Đăng xuất' && onLogout()}
                        className={`flex w-full items-center gap-3 px-4 py-2.5 text-sm font-medium transition-colors hover:bg-[#2d2d2e] ${item.color}`}
                      >
                        {item.icon} {item.label}
                      </button>
                    )
                  )}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};