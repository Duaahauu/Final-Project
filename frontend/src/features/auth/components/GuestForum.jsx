import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  HomeOutlined,
  SearchOutlined,
  FireOutlined,
  ClockCircleOutlined,
  FilterOutlined,
  CaretUpFilled,
  CaretDownFilled,
  MessageOutlined,
  ShareAltOutlined,
  BookOutlined,
  EllipsisOutlined,
  GlobalOutlined,
  StarOutlined,
  ThunderboltOutlined,
  MobileOutlined,
  RocketOutlined,
  CloseOutlined,
  TrophyOutlined,
  LaptopOutlined,
  BgColorsOutlined,
  SolutionOutlined,
  LockOutlined,
} from '@ant-design/icons';

/* ═══════════════════════════ DATA ═══════════════════════════ */

const CATEGORIES = [
  { icon: <LaptopOutlined />,      color: 'text-blue-400',   bg: 'bg-blue-500/20',   label: 'Development' },
  { icon: <BgColorsOutlined />,    color: 'text-pink-400',   bg: 'bg-pink-500/20',   label: 'Design' },
  { icon: <ThunderboltOutlined />, color: 'text-yellow-400', bg: 'bg-yellow-500/20', label: 'Technology' },
  { icon: <SolutionOutlined />,    color: 'text-orange-400', bg: 'bg-orange-500/20', label: 'Career' },
];

const POSTS = [
  {
    id: 1,
    community: 'f/Frontend', communityColor: 'bg-pink-500',
    author: 'u/nguyenvana', timeAgo: '2 giờ trước', badge: 3,
    votes: 233,
    title: 'Cách tối ưu performance React app với useMemo và useCallback',
    excerpt: 'Mình vừa test performance app của mình và thấy re-render quá nhiều. Có ai có kinh nghiệm về useMemo và useCallback không? Share kinh nghiệm với...',
    image: null, comments: 67,
  },
  {
    id: 2,
    community: 'f/Backend', communityColor: 'bg-green-600',
    author: 'u/devmaster', timeAgo: '4 giờ trước', badge: 7,
    votes: 857,
    title: 'Node.js vs Go - So sánh hiệu năng cho microservices [Benchmarks inside]',
    excerpt: 'Mình đã làm benchmark chi tiết giữa Node.js và Go cho microservices architecture. Results khá bất ngờ...',
    image: 'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=700&q=80',
    comments: 156,
  },
  {
    id: 3,
    community: 'f/DevOps', communityColor: 'bg-orange-400',
    author: 'u/techguru', timeAgo: '6 giờ trước', badge: 5,
    votes: 412,
    title: 'Kubernetes cluster tự deploy với GitHub Actions — hướng dẫn end-to-end',
    excerpt: 'Sau 2 tuần setup, mình đã có pipeline CI/CD hoàn chỉnh. Từ push code đến deploy production chỉ mất 4 phút...',
    image: null, comments: 94,
  },
  {
    id: 4,
    community: 'f/AI_ML', communityColor: 'bg-purple-500',
    author: 'u/aienthusiast', timeAgo: '8 giờ trước', badge: null,
    votes: 318,
    title: 'Fine-tuning LLaMA 3 trên dữ liệu tiếng Việt — kết quả sau 2 tuần',
    excerpt: 'Sau khi train trên dataset ~50k câu tiếng Việt, mô hình đã cải thiện đáng kể khả năng hiểu ngữ cảnh. Chia sẻ toàn bộ script và kết quả...',
    image: null, comments: 43,
  },
];

/* ══════════════════════ AUTH GATE HOOK ══════════════════════ */

const useAuthGate = () => {
  const navigate = useNavigate();
  return () => navigate('/login');
};

/* ══════════════════════ GUEST NAVBAR ══════════════════════ */

const GuestNavbar = () => {
  const navigate = useNavigate();
  return (
    <header className="sticky top-0 z-50 border-b border-[#343536] bg-[#1a1a1b]">
      <div className="flex h-14 w-full items-center gap-4 px-6">
        {/* Logo */}
        <a href="/" className="flex flex-shrink-0 items-center gap-2 no-underline">
          <div className="flex h-8 w-8 items-center justify-center rounded-full bg-[#ff4500] text-sm font-bold text-white">
            F
          </div>
          <span className="text-base font-bold text-white">Forum.io</span>
        </a>

        {/* Search */}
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

        {/* Auth buttons */}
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

/* ══════════════════════ LEFT SIDEBAR ══════════════════════ */

const LeftSidebar = ({ onGate }) => {
  const [active, setActive] = useState('Trang chủ');
  return (
    <aside className="w-[220px] flex-shrink-0">
      <div className="sticky top-[57px] flex flex-col gap-1">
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

        {CATEGORIES.map(({ icon, color, bg, label }) => (
          <button
            key={label}
            onClick={() => setActive(label)}
            className={`flex w-full items-center gap-3 rounded-lg px-4 py-2.5 text-left transition-colors ${
              active === label ? 'bg-[#2d2d2e]' : 'hover:bg-[#2d2d2e]'
            }`}
          >
            <div className={`flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-lg ${bg} text-sm ${color}`}>
              {icon}
            </div>
            <p className={`m-0 truncate text-sm font-medium ${active === label ? 'text-white' : 'text-[#d7dadc]'}`}>{label}</p>
          </button>
        ))}

        {/* Join CTA */}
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
      </div>
    </aside>
  );
};

/* ══════════════════════ RIGHT SIDEBAR ══════════════════════ */

const RightSidebar = ({ onGate }) => (
  <aside className="w-[312px] flex-shrink-0">
    <div className="sticky top-[57px] flex flex-col gap-3">
      <div className="rounded-xl border border-[#343536] bg-[#1e1e1f] p-4">
        <div className="mb-3 flex items-center gap-2">
          <GlobalOutlined className="text-[#818384]" />
          <span className="text-sm font-bold text-[#d7dadc]">Thống kê cộng đồng</span>
        </div>
        <div className="flex flex-col gap-2.5">
          {[
            { label: 'Thành viên',        value: '142,483', color: 'text-white' },
            { label: 'Đang online',        value: '8,234',   color: 'text-green-400', dot: true },
            { label: 'Bài viết hôm nay',   value: '347',     color: 'text-white' },
            { label: 'Comments hôm nay',   value: '2,156',   color: 'text-white' },
          ].map(({ label, value, color, dot }) => (
            <div key={label} className="flex items-center justify-between">
              <span className="flex items-center gap-1.5 text-sm text-[#818384]">
                {dot && <span className="h-2 w-2 rounded-full bg-green-400" />}
                {label}
              </span>
              <span className={`text-sm font-bold ${color}`}>{value}</span>
            </div>
          ))}
        </div>
        <button
          onClick={onGate}
          className="mt-4 w-full rounded-full bg-[#ff4500] py-2 text-sm font-bold text-white hover:bg-[#e03d00]"
        >
          Tham gia ngay
        </button>
      </div>
      <p className="text-center text-xs text-[#818384]">About · Help · Terms · Privacy</p>
    </div>
  </aside>
);

/* ══════════════════════ LOGIN PROMPT MODAL ══════════════════════ */

const LoginPrompt = ({ onClose, onLogin, onRegister }) => (
  <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 px-4">
    <div className="w-full max-w-sm rounded-xl border border-[#343536] bg-[#1e1e1f] p-6 shadow-2xl">
      <div className="mb-4 flex items-center justify-between">
        <div className="flex h-10 w-10 items-center justify-center rounded-full bg-[#ff4500]/15">
          <LockOutlined className="text-lg text-[#ff4500]" />
        </div>
        <button
          onClick={onClose}
          className="flex h-8 w-8 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white"
        >
          <CloseOutlined />
        </button>
      </div>
      <h3 className="m-0 mb-1 text-base font-bold text-white">Đăng nhập để tiếp tục</h3>
      <p className="m-0 mb-5 text-sm text-[#818384]">
        Bạn cần đăng nhập để thích, bình luận, lưu bài viết và nhiều tính năng khác.
      </p>
      <div className="flex flex-col gap-2">
        <button
          onClick={onLogin}
          className="w-full rounded-full bg-[#ff4500] py-2.5 text-sm font-bold text-white hover:bg-[#e03d00]"
        >
          Đăng nhập
        </button>
        <button
          onClick={onRegister}
          className="w-full rounded-full border border-[#343536] py-2.5 text-sm font-bold text-[#d7dadc] hover:border-[#818384] hover:bg-[#2d2d2e]"
        >
          Tạo tài khoản mới
        </button>
      </div>
    </div>
  </div>
);

/* ══════════════════════ POST DETAIL MODAL (GUEST) ══════════════════════ */

const PostDetailModal = ({ post, onClose, onGate }) => (
  <div className="fixed inset-0 z-50 flex items-start justify-center overflow-y-auto bg-black/75 px-4 py-8">
    <div className="w-full max-w-2xl rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
      <div className="flex items-center justify-between border-b border-[#343536] px-5 py-4">
        <h2 className="m-0 text-base font-bold text-white">Chi tiết bài viết</h2>
        <button
          onClick={onClose}
          className="flex h-8 w-8 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white"
        >
          <CloseOutlined />
        </button>
      </div>

      <div className="p-5">
        {/* Meta */}
        <div className="mb-3 flex flex-wrap items-center gap-2 text-xs text-[#818384]">
          <div className={`flex h-5 w-5 flex-shrink-0 items-center justify-center rounded-full ${post.communityColor} text-[10px] text-white`}>
            <GlobalOutlined />
          </div>
          <span className="font-medium text-[#d7dadc]">{post.community}</span>
          <span>·</span>
          <span>{post.author}</span>
          <span>·</span>
          <span>{post.timeAgo}</span>
          {post.badge && (
            <span className="flex items-center gap-0.5 rounded-full bg-yellow-500/20 px-2 py-0.5 font-bold text-yellow-400">
              <TrophyOutlined className="text-[10px]" /> {post.badge}
            </span>
          )}
        </div>

        <h3 className="m-0 mb-3 text-lg font-bold leading-snug text-white">{post.title}</h3>
        <p className="m-0 mb-4 text-sm leading-relaxed text-[#d7dadc]">{post.excerpt}</p>

        {post.image && (
          <div className="mb-4 overflow-hidden rounded-lg">
            <img src={post.image} alt="" className="max-h-[400px] w-full object-cover" />
          </div>
        )}

        {/* Actions — all gated */}
        <div className="mb-5 flex items-center gap-1 border-b border-[#343536] pb-4">
          <button
            onClick={onGate}
            className="flex items-center gap-1 rounded-full bg-[#272729] px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]"
          >
            <CaretUpFilled /> {post.votes} <CaretDownFilled />
          </button>
          <button onClick={onGate} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
            <MessageOutlined /> {post.comments} Bình luận
          </button>
          <button onClick={onGate} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
            <ShareAltOutlined /> Chia sẻ
          </button>
          <button onClick={onGate} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
            <BookOutlined /> Lưu
          </button>
        </div>

        {/* Comments gated */}
        <div>
          <h4 className="m-0 mb-4 text-sm font-bold text-[#d7dadc]">Bình luận</h4>
          <button
            onClick={onGate}
            className="flex w-full flex-col items-center gap-2 rounded-xl border border-dashed border-[#343536] py-8 transition-colors hover:border-[#ff4500] hover:bg-[#ff4500]/5"
          >
            <LockOutlined className="text-xl text-[#818384]" />
            <p className="m-0 text-sm font-medium text-[#818384]">Đăng nhập để xem và viết bình luận</p>
          </button>
        </div>
      </div>
    </div>
  </div>
);

/* ══════════════════════ GUEST POST CARD ══════════════════════ */

const GuestPostCard = ({ post, onOpenDetail, onGate }) => (
  <div className="rounded-xl border border-[#343536] bg-[#1e1e1f] px-4 pt-3 pb-2 transition-colors hover:border-[#525253]">
    {/* Meta row */}
    <div className="mb-2 flex items-center justify-between">
      <div className="flex items-center gap-2 text-xs text-[#818384]">
        <div className={`flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full ${post.communityColor} text-[10px] text-white`}>
          <GlobalOutlined />
        </div>
        <span className="cursor-pointer font-semibold text-[#d7dadc] hover:underline">{post.community}</span>
        <span>·</span>
        <span>{post.timeAgo}</span>
        <span>·</span>
        <span className="cursor-pointer hover:underline">{post.author}</span>
        {post.badge && (
          <span className="flex items-center gap-0.5 rounded-full bg-yellow-500/20 px-2 py-0.5 font-bold text-yellow-400">
            <TrophyOutlined className="text-[10px]" /> {post.badge}
          </span>
        )}
      </div>
      <button
        onClick={onGate}
        className="rounded-full border border-[#818384] px-3.5 py-1 text-xs font-bold text-[#d7dadc] hover:border-white hover:text-white"
      >
        Tham gia
      </button>
    </div>

    {/* Title */}
    <h2
      onClick={onOpenDetail}
      className="m-0 mb-2 cursor-pointer text-[15px] font-semibold leading-snug text-white hover:text-[#ff4500]"
    >
      {post.title}
    </h2>

    {/* Excerpt */}
    <p className="m-0 mb-3 line-clamp-3 text-sm leading-relaxed text-[#9a9a9b]">
      {post.excerpt}
    </p>

    {post.image && (
      <div className="mb-3 overflow-hidden rounded-xl">
        <img src={post.image} alt="" className="max-h-[400px] w-full object-cover" />
      </div>
    )}

    {/* Actions — gated */}
    <div className="flex items-center gap-1">
      <button
        onClick={onGate}
        className="flex items-center gap-1 rounded-full bg-[#272729] px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]"
      >
        <CaretUpFilled /> <span className="min-w-[24px] text-center text-[#d7dadc]">{post.votes}</span> <CaretDownFilled />
      </button>
      <button onClick={onOpenDetail} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
        <MessageOutlined /> {post.comments} Bình luận
      </button>
      <button onClick={onGate} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
        <ShareAltOutlined /> Chia sẻ
      </button>
      <button onClick={onGate} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
        <BookOutlined /> Lưu
      </button>
      <button className="ml-auto flex h-7 w-7 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
        <EllipsisOutlined />
      </button>
    </div>
  </div>
);

/* ═════════════════════════ MAIN PAGE ════════════════════════ */

const FILTER_TABS = [
  { key: 'hot', icon: <FireOutlined />,        label: 'Hot' },
  { key: 'new', icon: <ClockCircleOutlined />,  label: 'Mới' },
];

export const GuestForum = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('hot');
  const [showPrompt, setShowPrompt] = useState(false);
  const [selectedPost, setSelectedPost] = useState(null);

  const requireAuth = useAuthGate();

  const handleGate = () => setShowPrompt(true);

  return (
    <div className="min-h-screen bg-[#1a1a1b]">
      <GuestNavbar />

      <div className="flex w-full gap-6 px-8 py-5">
        <LeftSidebar onGate={handleGate} />

        <main className="flex min-w-0 flex-1 flex-col gap-3 px-2">
          {/* Filter tabs */}
          <div className="flex items-center gap-1 rounded-lg border border-[#343536] bg-[#1e1e1f] px-2 py-2">
            {FILTER_TABS.map(({ key, icon, label }) => (
              <button
                key={key}
                onClick={() => setActiveTab(key)}
                className={`flex items-center gap-1.5 rounded-full px-4 py-1.5 text-sm font-bold transition-colors ${
                  activeTab === key
                    ? 'bg-white text-[#1a1a1b]'
                    : 'text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]'
                }`}
              >
                {icon} {label}
              </button>
            ))}
            <button className="ml-auto flex items-center gap-1.5 rounded-full px-3 py-1.5 text-sm font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
              <FilterOutlined />
            </button>
          </div>

          {/* Posts */}
          <div className="flex flex-col gap-2">
            {POSTS.map(post => (
              <GuestPostCard
                key={post.id}
                post={post}
                onOpenDetail={() => setSelectedPost(post)}
                onGate={handleGate}
              />
            ))}
          </div>
        </main>

        <RightSidebar onGate={handleGate} />
      </div>

      {/* Login prompt modal */}
      {showPrompt && (
        <LoginPrompt
          onClose={() => setShowPrompt(false)}
          onLogin={() => navigate('/login')}
          onRegister={() => navigate('/register')}
        />
      )}

      {/* Post detail modal */}
      {selectedPost && (
        <PostDetailModal
          post={selectedPost}
          onClose={() => setSelectedPost(null)}
          onGate={() => { setSelectedPost(null); setShowPrompt(true); }}
        />
      )}
    </div>
  );
};
