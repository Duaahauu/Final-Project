import { GlobalOutlined } from '@ant-design/icons';

const STATS = [
  { label: 'Thành viên',      value: '142,483', color: 'text-white' },
  { label: 'Đang online',     value: '8,234',   color: 'text-green-400', dot: true },
  { label: 'Bài viết hôm nay', value: '347',    color: 'text-white' },
  { label: 'Comments hôm nay', value: '2,156',  color: 'text-white' },
];

export const RightSidebar = ({ onGate }) => (
  <aside className="w-[312px] flex-shrink-0">
    <div className="sticky top-[49px] flex flex-col gap-3">
      <div className="rounded-lg border border-[#343536] bg-[#1e1e1f] p-4">
        <div className="mb-3 flex items-center gap-2">
          <GlobalOutlined className="text-[#818384]" />
          <span className="text-sm font-bold text-[#d7dadc]">Thống kê cộng đồng</span>
        </div>
        <div className="flex flex-col gap-2.5">
          {STATS.map(({ label, value, color, dot }) => (
            <div key={label} className="flex items-center justify-between">
              <span className="flex items-center gap-1.5 text-sm text-[#818384]">
                {dot && <span className="h-2 w-2 rounded-full bg-green-400" />}
                {label}
              </span>
              <span className={`text-sm font-bold ${color}`}>{value}</span>
            </div>
          ))}
        </div>

        {/* CTA chỉ hiện khi là guest */}
        {onGate && (
          <button
            onClick={onGate}
            className="mt-4 w-full rounded-full bg-[#ff4500] py-2 text-sm font-bold text-white hover:bg-[#e03d00]"
          >
            Tham gia ngay
          </button>
        )}
      </div>

      <p className="text-center text-xs text-[#818384]">About · Help · Terms · Privacy</p>
    </div>
  </aside>
);