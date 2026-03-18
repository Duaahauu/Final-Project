import { useState } from 'react';
import { HomeOutlined } from '@ant-design/icons';

export const LeftSidebar = ({ categories, onGate }) => {
  const [active, setActive] = useState('Trang chủ');

  const handleCategoryClick = (label) => {
    if (onGate) {
      onGate();
      return;
    }
    setActive(label);
  };

  return (
    <aside className="w-[220px] flex-shrink-0">
      <div className="sticky top-[49px] flex flex-col gap-1">
        <button
          onClick={() => setActive('Trang chủ')}
          className={`flex w-full items-center gap-3 rounded-lg px-4 py-3 text-left transition-colors ${
            active === 'Trang chủ' ? 'bg-[#2d2d2e]' : 'hover:bg-[#2d2d2e]'
          }`}
        >
          <div className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-lg bg-[#2d2d2e] text-base text-white">
            <HomeOutlined />
          </div>
          <div className="min-w-0">
            <p className="m-0 text-sm font-semibold text-white">Trang chủ</p>
            <p className="m-0 text-xs text-[#818384]">04120 bài viết</p>
          </div>
        </button>

        <div className="mt-2 px-4 pb-1">
          <p className="m-0 text-[11px] font-bold uppercase tracking-widest text-[#818384]">Danh mục</p>
        </div>

        {categories.map(({ id, icon, color, bg, label }) => {
          const isActive = active === label;
          return (
            <button
              key={id ?? label}
              onClick={() => handleCategoryClick(label)}
              className={`flex w-full items-center gap-3 rounded-lg px-4 py-2.5 text-left transition-colors ${
                isActive ? 'bg-[#2d2d2e]' : 'hover:bg-[#2d2d2e]'
              }`}
            >
              <div className={`flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-lg ${bg} text-sm ${color}`}>
                {icon}
              </div>
              <p className={`m-0 truncate text-sm font-medium ${isActive ? 'text-white' : 'text-[#d7dadc]'}`}>
                {label}
              </p>
            </button>
          );
        })}

        {/* Join CTA — chỉ hiện khi là guest (có onGate) */}
        {onGate && (
          <div className="mt-4 rounded-xl border border-[#343536] bg-[#1e1e1f] p-4 text-center">
            <p className="m-0 mb-1 text-sm font-bold text-white">Tham gia cộng đồng</p>
            <p className="m-0 mb-3 text-xs text-[#818384]">Đăng ký để tạo bài, bình luận và kết nối.</p>
            <button
              onClick={onGate}
              className="w-full rounded-full bg-[#ff4500] py-2 text-xs font-bold text-white hover:bg-[#e03d00]"
            >
              Đăng ký ngay
            </button>
          </div>
        )}
      </div>
    </aside>
  );
};