import { useState, useRef, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import {
  fetchPosts,
  createPost,
  votePost,
  fetchSubforums,
  createSubforum,
  fetchCategories,
  setFilter,
} from '../store/forumSlice';
import { fetchProfile } from '../store/authslice';
import {
  HomeOutlined,
  SearchOutlined,
  PlusOutlined,
  BellOutlined,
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
  UserOutlined,
  SettingOutlined,
  LogoutOutlined,
  CloseOutlined,
  EditOutlined,
  PictureOutlined,
  LinkOutlined,
  TeamOutlined,
  LaptopOutlined,
  BgColorsOutlined,
  SolutionOutlined,
  DownOutlined as ChevronDown,
} from '@ant-design/icons';

/* ═══════════════════════════ DATA ═══════════════════════════ */

const COMMUNITIES = [
  { icon: <GlobalOutlined />, bg: 'bg-green-600', label: 'f/Backend', members: '8.2k members' },
  { icon: <StarOutlined />, bg: 'bg-pink-500', label: 'f/Frontend', members: '9.5k members' },
  { icon: <ThunderboltOutlined />, bg: 'bg-orange-400', label: 'f/DevOps', members: '5.3k members' },
  { icon: <MobileOutlined />, bg: 'bg-yellow-500', label: 'f/Mobile', members: '6.7k members' },
  { icon: <RocketOutlined />, bg: 'bg-purple-500', label: 'f/AI_ML', members: '11.2k members' },
];

const CATEGORIES = [
  { icon: <LaptopOutlined />, color: 'text-blue-400',   bg: 'bg-blue-500/20',   label: 'Development' },
  { icon: <BgColorsOutlined />, color: 'text-pink-400',  bg: 'bg-pink-500/20',   label: 'Design' },
  { icon: <ThunderboltOutlined />, color: 'text-yellow-400', bg: 'bg-yellow-500/20', label: 'Technology' },
  { icon: <SolutionOutlined />, color: 'text-orange-400', bg: 'bg-orange-500/20', label: 'Career' },
];

/* ─── mapping helpers: backend → display ─── */

const SUBFORUM_BG_COLORS = [
  'bg-green-600','bg-pink-500','bg-orange-400','bg-yellow-500',
  'bg-purple-500','bg-blue-500','bg-red-500','bg-teal-500',
];
const SUBFORUM_ICONS = [
  <GlobalOutlined />, <StarOutlined />, <ThunderboltOutlined />,
  <MobileOutlined />, <RocketOutlined />, <TeamOutlined />,
];

function mapSubforum(sub, idx) {
  const name = sub.name ?? sub.label ?? '';
  return {
    id: sub.id,
    icon: SUBFORUM_ICONS[idx % SUBFORUM_ICONS.length],
    bg: SUBFORUM_BG_COLORS[idx % SUBFORUM_BG_COLORS.length],
    label: name.startsWith('f/') ? name : `f/${name}`,
    members: sub.memberCount != null
      ? `${Number(sub.memberCount).toLocaleString()} members`
      : sub.members ?? '1 member',
  };
}

const CATEGORY_PRESETS = {
  Development: { icon: <LaptopOutlined />,       color: 'text-blue-400',   bg: 'bg-blue-500/20'   },
  Design:      { icon: <BgColorsOutlined />,      color: 'text-pink-400',   bg: 'bg-pink-500/20'   },
  Technology:  { icon: <ThunderboltOutlined />,   color: 'text-yellow-400', bg: 'bg-yellow-500/20' },
  Career:      { icon: <SolutionOutlined />,      color: 'text-orange-400', bg: 'bg-orange-500/20' },
};
const CATEGORY_FALLBACK_COLORS = [
  { color: 'text-blue-400',   bg: 'bg-blue-500/20'   },
  { color: 'text-pink-400',   bg: 'bg-pink-500/20'   },
  { color: 'text-yellow-400', bg: 'bg-yellow-500/20' },
  { color: 'text-orange-400', bg: 'bg-orange-500/20' },
  { color: 'text-green-400',  bg: 'bg-green-500/20'  },
];

function mapCategory(cat, idx) {
  const name = cat.name ?? cat.label ?? '';
  const preset = CATEGORY_PRESETS[name] ?? {};
  const fallback = CATEGORY_FALLBACK_COLORS[idx % CATEGORY_FALLBACK_COLORS.length];
  return {
    id: cat.id,
    icon: preset.icon ?? <GlobalOutlined />,
    color: preset.color ?? fallback.color,
    bg: preset.bg ?? fallback.bg,
    label: name,
  };
}

const POSTS = [
  {
    id: 1,
    community: 'f/Frontend', communityColor: 'bg-pink-500',
    author: 'u/nguyenvana', karma: '12.5k karma', timeAgo: '2 giờ trước', badge: 3,
    votes: 233, voted: null,
    title: 'Cách tối ưu performance React app với useMemo và useCallback',
    excerpt: 'Mình vừa test performance app của mình và thấy re-render quá nhiều. Có ai có kinh nghiệm về useMemo và useCallback không? Share kinh nghiệm với...',
    image: null,
    tags: ['#react', '#performance', '#hooks'],
    comments: 67,
  },
  {
    id: 2,
    community: 'f/Backend', communityColor: 'bg-green-600',
    author: 'u/devmaster', karma: '28.3k karma', timeAgo: '4 giờ trước', badge: 7,
    votes: 857, voted: 'down',
    title: 'Node.js vs Go - So sánh hiệu năng cho microservices [Benchmarks inside]',
    excerpt: 'Mình đã làm benchmark chi tiết giữa Node.js và Go cho microservices architecture. Results khá bất ngờ...',
    image: 'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=700&q=80',
    tags: ['#nodejs', '#golang', '#microservices', '#benchmark'],
    comments: 156,
  },
  {
    id: 3,
    community: 'f/DevOps', communityColor: 'bg-orange-400',
    author: 'u/techguru', karma: '45.7k karma', timeAgo: '6 giờ trước', badge: 5,
    votes: 412, voted: null,
    title: 'Kubernetes cluster tự deploy với GitHub Actions — hướng dẫn end-to-end',
    excerpt: 'Sau 2 tuần setup, mình đã có pipeline CI/CD hoàn chỉnh. Từ push code đến deploy production chỉ mất 4 phút...',
    image: null,
    tags: ['#kubernetes', '#cicd', '#githubactions', '#devops'],
    comments: 94,
  },
];

/* ══════════════════════ CREATE POST MODAL ══════════════════════ */

const CreatePostModal = ({ onClose, onOpenCreateSubforum, communities, onSubmit, defaultCommunity }) => {
  const [tab, setTab] = useState('text');
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [community, setCommunity] = useState(defaultCommunity ?? null);
  const [showCommunity, setShowCommunity] = useState(false);
  const [searchSub, setSearchSub] = useState('');
  const subRef = useRef(null);
  const searchRef = useRef(null);

  useEffect(() => {
    const handler = (e) => {
      if (subRef.current && !subRef.current.contains(e.target)) setShowCommunity(false);
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  useEffect(() => {
    if (showCommunity) searchRef.current?.focus();
  }, [showCommunity]);

  const filtered = communities.filter(c =>
    c.label.toLowerCase().includes(searchSub.toLowerCase())
  );

  const selected = communities.find(c => c.label === community);

  const handleSubmit = () => {
    if (!title.trim() || !community) return;
    const sel = communities.find(c => c.label === community);
    onSubmit({
      title: title.trim(),
      content: content.trim(),
      subForumId: sel?.id ?? null,
    });
    onClose();
  };

  const TABS = [
    { key: 'text',  icon: <EditOutlined />,    label: 'Văn bản' },
    { key: 'image', icon: <PictureOutlined />,  label: 'Hình ảnh' },
    { key: 'link',  icon: <LinkOutlined />,     label: 'Liên kết' },
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 px-4">
      <div className="w-full max-w-2xl rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-[#343536] px-5 py-4">
          <h2 className="m-0 text-base font-bold text-white">Tạo bài viết</h2>
          <button
            onClick={onClose}
            className="flex h-8 w-8 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white"
          >
            <CloseOutlined />
          </button>
        </div>

        <div className="p-5">
          {/* Subforum picker + Tạo subforum on same row */}
          <div className="mb-4 flex items-center gap-2">
            <div className="relative flex-1" ref={subRef}>

            {/* CLOSED: pill button */}
            {!showCommunity && (
              <button
                onClick={() => { setShowCommunity(true); setSearchSub(''); }}
                className="flex items-center gap-2 rounded-full border border-[#343536] bg-[#272729] px-3 py-2 text-sm hover:border-[#818384]"
              >
                {selected ? (
                  <div className={`flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full ${selected.bg} text-xs text-white`}>
                    {selected.icon}
                  </div>
                ) : (
                  <div className="flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full border border-[#818384] text-[10px] font-bold text-[#818384]">
                    f/
                  </div>
                )}
                <span className={selected ? 'text-white' : 'text-[#d7dadc]'}>
                  {selected ? selected.label : 'Chọn subforum'}
                </span>
                <ChevronDown className="text-[10px] text-[#818384]" />
              </button>
            )}

            {/* OPEN: search input replaces button */}
            {showCommunity && (
              <div className="relative">
                <SearchOutlined className="absolute left-3.5 top-1/2 -translate-y-1/2 text-sm text-[#818384]" />
                <input
                  ref={searchRef}
                  type="text"
                  placeholder="Chọn subforum"
                  value={searchSub}
                  onChange={e => setSearchSub(e.target.value)}
                  className="w-full rounded-full border border-white bg-[#272729] py-2 pl-9 pr-4 text-sm text-white outline-none placeholder:text-[#818384]"
                />
              </div>
            )}

            {/* Results dropdown */}
            {showCommunity && (
              <div className="absolute left-0 top-full z-20 mt-1 w-full overflow-hidden rounded-lg border border-[#343536] bg-[#1a1a1b] shadow-2xl">
                <div className="max-h-52 overflow-y-auto py-1">
                  {filtered.length > 0 ? filtered.map(({ icon, bg, label, members }) => (
                    <button
                      key={label}
                      onClick={() => { setCommunity(label); setShowCommunity(false); setSearchSub(''); }}
                      className={`flex w-full items-center gap-2.5 px-3 py-2.5 text-sm transition-colors hover:bg-[#2d2d2e] ${
                        community === label ? 'bg-[#2d2d2e]' : ''
                      }`}
                    >
                      <div className={`flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-full ${bg} text-xs text-white`}>
                        {icon}
                      </div>
                      <div className="text-left">
                        <p className="m-0 font-medium text-white">{label}</p>
                        <p className="m-0 text-xs text-[#818384]">{members}</p>
                      </div>
                      {community === label && (
                        <span className="ml-auto text-[#ff4500]">✓</span>
                      )}
                    </button>
                  )) : (
                    <p className="px-4 py-3 text-center text-sm text-[#818384]">Không tìm thấy subforum</p>
                  )}
                </div>
              </div>
            )}
            </div>

            {/* Tạo subforum button — same row */}
            <button
              onClick={onOpenCreateSubforum}
              className="flex flex-shrink-0 items-center gap-1.5 rounded-full border border-dashed border-[#343536] px-3 py-2 text-sm font-bold text-[#818384] transition-colors hover:border-[#ff4500] hover:text-[#ff4500]"
            >
              <TeamOutlined /> Tạo subforum
            </button>
          </div>

          {/* Tabs */}
          <div className="mb-4 flex gap-0 rounded-lg border border-[#343536] bg-[#272729] p-1">
            {TABS.map(({ key, icon, label }) => (
              <button
                key={key}
                onClick={() => setTab(key)}
                className={`flex flex-1 items-center justify-center gap-1.5 rounded-md py-2 text-sm font-bold transition-colors ${
                  tab === key
                    ? 'bg-[#1e1e1f] text-white shadow'
                    : 'text-[#818384] hover:text-[#d7dadc]'
                }`}
              >
                {icon} {label}
              </button>
            ))}
          </div>

          {/* Title */}
          <input
            type="text"
            placeholder="Tiêu đề bài viết..."
            value={title}
            onChange={e => setTitle(e.target.value)}
            maxLength={300}
            className="mb-3 w-full rounded-lg border border-[#343536] bg-[#272729] px-4 py-3 text-sm text-white outline-none placeholder:text-[#818384] focus:border-[#818384]"
          />

          {/* Content area by tab */}
          {tab === 'text' && (
            <textarea
              placeholder="Nội dung (tuỳ chọn)"
              value={content}
              onChange={e => setContent(e.target.value)}
              rows={5}
              className="mb-3 w-full resize-none rounded-lg border border-[#343536] bg-[#272729] px-4 py-3 text-sm text-white outline-none placeholder:text-[#818384] focus:border-[#818384]"
            />
          )}
          {tab === 'image' && (
            <div className="mb-3 flex flex-col items-center justify-center gap-2 rounded-lg border-2 border-dashed border-[#343536] py-10 hover:border-[#818384]">
              <PictureOutlined className="text-3xl text-[#818384]" />
              <p className="m-0 text-sm text-[#818384]">Kéo thả ảnh vào đây hoặc</p>
              <button className="rounded-full border border-[#ff4500] px-4 py-1.5 text-sm font-bold text-[#ff4500] hover:bg-[#ff4500]/10">
                Chọn ảnh
              </button>
            </div>
          )}
          {tab === 'link' && (
            <input
              type="url"
              placeholder="https://..."
              className="mb-3 w-full rounded-lg border border-[#343536] bg-[#272729] px-4 py-3 text-sm text-white outline-none placeholder:text-[#818384] focus:border-[#818384]"
            />
          )}

          <div className="mb-2" />

          {/* Actions */}
          <div className="flex justify-end gap-3">
            <button
              onClick={onClose}
              className="rounded-full border border-[#343536] px-5 py-2 text-sm font-bold text-[#d7dadc] hover:border-[#818384] hover:bg-[#2d2d2e]"
            >
              Huỷ
            </button>
            <button
              onClick={handleSubmit}
              disabled={!title.trim() || !community}
              className="rounded-full bg-[#ff4500] px-6 py-2 text-sm font-bold text-white transition-all hover:bg-[#e03d00] disabled:cursor-not-allowed disabled:opacity-40"
            >
              Đăng bài
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

/* ══════════════════════ CREATE SUBFORUM MODAL ══════════════════════ */

const CreateSubforumModal = ({ onClose, onSubmit, categories = [] }) => {
  const [name, setName] = useState('');
  const [desc, setDesc] = useState('');
  const [categoryId, setCategoryId] = useState(null);

  // slug tự sinh từ name: chữ thường, thay _ thành -
  const slug = name.trim().replace(/_/g, '-').toLowerCase();

  const hasCategories = categories.length > 0;
  const canSubmit = name.trim() && (!hasCategories || categoryId != null);

  const handleSubmit = () => {
    if (!canSubmit) return;
    // Gửi đúng theo SubForumRequest DTO của BE
    const payload = {
      name: name.trim(),
      slug,
      description: desc.trim() || undefined,
      categoryId: categoryId ?? undefined,
    };
    onSubmit(payload);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 px-4">
      <div className="w-full max-w-lg rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-[#343536] px-5 py-4">
          <div className="flex items-center gap-2">
            <TeamOutlined className="text-[#ff4500]" />
            <h2 className="m-0 text-base font-bold text-white">Tạo Subforum mới</h2>
          </div>
          <button
            onClick={onClose}
            className="flex h-8 w-8 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white"
          >
            <CloseOutlined />
          </button>
        </div>

        <div className="p-5">
          {/* Category selector — chỉ hiện khi DB có data */}
          {hasCategories && (
            <div className="mb-4">
              <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#818384]">
                Danh mục
              </label>
              <div className="flex flex-wrap gap-2">
                {categories.map(({ id, name: catName }) => (
                  <button
                    key={id}
                    type="button"
                    onClick={() => setCategoryId(id)}
                    className={`rounded-full border px-3 py-1.5 text-sm font-medium transition-colors ${
                      categoryId === id
                        ? 'border-[#ff4500] bg-[#ff4500]/15 text-white'
                        : 'border-[#343536] bg-[#272729] text-[#d7dadc] hover:border-[#818384]'
                    }`}
                  >
                    {catName}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Subforum name */}
          <div className="mb-4">
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#818384]">
              Tên subforum
            </label>
            <div className="flex items-center overflow-hidden rounded-lg border border-[#343536] bg-[#272729] focus-within:border-[#818384]">
              <span className="flex-shrink-0 border-r border-[#343536] px-3 py-3 text-sm font-bold text-[#ff4500]">f/</span>
              <input
                type="text"
                placeholder="tên_subforum"
                value={name}
                onChange={e => setName(e.target.value.replace(/\s/g, '_').toLowerCase())}
                className="flex-1 bg-transparent px-3 py-3 text-sm text-white outline-none placeholder:text-[#818384]"
              />
            </div>
            <p className="mt-1 text-xs text-[#818384]">Chỉ dùng chữ thường, số và dấu gạch dưới. Không thể thay đổi sau khi tạo.</p>
          </div>

          {/* Description */}
          <div className="mb-4">
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#818384]">
              Mô tả ngắn
            </label>
            <input
              type="text"
              placeholder="Mô tả subforum của bạn trong 1 câu..."
              value={desc}
              onChange={e => setDesc(e.target.value)}
              maxLength={120}
              className="w-full rounded-lg border border-[#343536] bg-[#272729] px-4 py-3 text-sm text-white outline-none placeholder:text-[#818384] focus:border-[#818384]"
            />
            <p className="mt-1 text-right text-xs text-[#818384]">{desc.length}/120</p>
          </div>

          {/* Actions */}
          <div className="flex justify-end gap-3">
            <button
              onClick={onClose}
              className="rounded-full border border-[#343536] px-5 py-2 text-sm font-bold text-[#d7dadc] hover:border-[#818384] hover:bg-[#2d2d2e]"
            >
              Huỷ
            </button>
            <button
              onClick={handleSubmit}
              disabled={!canSubmit}
              className="rounded-full bg-[#ff4500] px-6 py-2 text-sm font-bold text-white transition-all hover:bg-[#e03d00] disabled:cursor-not-allowed disabled:opacity-40"
            >
              Tạo subforum
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

/* ═══════════════════════════ NAVBAR ═══════════════════════════ */

const Navbar = ({ onCreatePost }) => {
  const navigate = useNavigate();
  const [showUserMenu, setShowUserMenu] = useState(false);
  const menuRef = useRef(null);

  useEffect(() => {
    const handler = (e) => {
      if (menuRef.current && !menuRef.current.contains(e.target)) setShowUserMenu(false);
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const USER_MENU = [
    { icon: <UserOutlined />, label: 'Trang cá nhân', color: 'text-[#d7dadc]' },
    { icon: <SettingOutlined />, label: 'Cài đặt', color: 'text-[#d7dadc]' },
    { divider: true },
    { icon: <LogoutOutlined />, label: 'Đăng xuất', color: 'text-red-400' },
  ];

  return (
    <header className="sticky top-0 z-50 border-b border-[#343536] bg-[#1a1a1b]">
      <div className="flex h-14 w-full items-center gap-4 px-6">

        {/* Logo */}
        <a href="/forum" className="flex flex-shrink-0 items-center no-underline">
          <span className="text-base font-bold text-white">Forum<span className="text-[#ff4500]">.</span>io</span>
        </a>

        {/* Search — centered with constrained width */}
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

        {/* Actions */}
        <div className="flex flex-shrink-0 items-center gap-2">
          {/* Create post */}
          <button
            onClick={onCreatePost}
            className="flex items-center gap-1.5 rounded-full bg-[#ff4500] px-4 py-2 text-sm font-bold text-white transition-colors hover:bg-[#e03d00]"
          >
            <PlusOutlined /> Tạo bài viết
          </button>

          {/* Message */}
          <button className="flex h-9 w-9 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white">
            <MessageOutlined className="text-base" />
          </button>

          {/* Bell */}
          <button className="relative flex h-9 w-9 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white">
            <BellOutlined className="text-base" />
            <span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-[#ff4500]" />
          </button>

          {/* User icon + dropdown */}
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
                        onClick={() => item.label === 'Đăng xuất' && navigate('/login')}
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

/* ═══════════════════════ LEFT SIDEBAR ═══════════════════════ */

const LeftSidebar = ({ categories }) => {
  const [active, setActive] = useState('Trang chủ');
  return (
    <aside className="w-[220px] flex-shrink-0">
      <div className="sticky top-[49px] flex flex-col gap-1">
        {/* Trang chủ */}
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

        {/* Divider + label */}
        <div className="mt-2 px-4 pb-1">
          <p className="m-0 text-[11px] font-bold uppercase tracking-widest text-[#818384]">Danh mục</p>
        </div>

        {/* Categories */}
        {categories.map(({ id, icon, color, bg, label }) => {
          const on = active === label;
          return (
            <button
              key={id ?? label}
              onClick={() => setActive(label)}
              className={`flex w-full items-center gap-3 rounded-lg px-4 py-2.5 text-left transition-colors ${
                on ? 'bg-[#2d2d2e]' : 'hover:bg-[#2d2d2e]'
              }`}
            >
              <div className={`flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-lg ${bg} text-sm ${color}`}>
                {icon}
              </div>
              <p className={`m-0 truncate text-sm font-medium ${on ? 'text-white' : 'text-[#d7dadc]'}`}>{label}</p>
            </button>
          );
        })}
      </div>
    </aside>
  );
};

/* ═══════════════════════ RIGHT SIDEBAR ══════════════════════ */

const RightSidebar = () => (
  <aside className="w-[312px] flex-shrink-0">
    <div className="sticky top-[49px] flex flex-col gap-3">
      {/* Community stats */}
      <div className="rounded-lg border border-[#343536] bg-[#1e1e1f] p-4">
        <div className="mb-3 flex items-center gap-2">
          <GlobalOutlined className="text-[#818384]" />
          <span className="text-sm font-bold text-[#d7dadc]">Thống kê cộng đồng</span>
        </div>
        <div className="flex flex-col gap-2.5">
          {[
            { label: 'Thành viên', value: '142,483', color: 'text-white' },
            { label: 'Đang online', value: '8,234', color: 'text-green-400', dot: true },
            { label: 'Bài viết hôm nay', value: '347', color: 'text-white' },
            { label: 'Comments hôm nay', value: '2,156', color: 'text-white' },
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
      </div>

      {/* Footer */}
      <p className="text-center text-xs text-[#818384]">
        About · Help · Terms · Privacy
      </p>
    </div>
  </aside>
);

/* ══════════════════════ POST DETAIL MODAL ══════════════════════ */

const PostDetailModal = ({ post, onClose }) => {
  const [voted, setVoted] = useState(post.voted);
  const count =
    voted === 'up' ? post.votes + 1 :
    voted === 'down' ? post.votes - 1 :
    post.votes;

  return (
    <div className="fixed inset-0 z-50 flex items-start justify-center overflow-y-auto bg-black/75 px-4 py-8">
      <div className="w-full max-w-2xl rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
        {/* Header */}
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
          {/* Post meta */}
          <div className="mb-3 flex flex-wrap items-center gap-2 text-xs text-[#818384]">
            <div className={`flex h-5 w-5 flex-shrink-0 items-center justify-center rounded-full ${post.communityColor} text-[10px] text-white`}>
              <GlobalOutlined />
            </div>
            <span className="font-medium text-[#d7dadc]">{post.community}</span>
            <span>·</span>
            <span>Posted by <span className="cursor-pointer hover:underline">{post.author}</span></span>
            <span className="rounded-full bg-[#2d2d2e] px-1.5 py-0.5 text-[#d7dadc]">{post.karma}</span>
            <span>·</span>
            <span>{post.timeAgo}</span>
          </div>

          {/* Title */}
          <h3 className="m-0 mb-3 text-lg font-bold leading-snug text-white">
            {post.title}
          </h3>

          {/* Content */}
          <p className="m-0 mb-4 text-sm leading-relaxed text-[#d7dadc]">
            {post.excerpt}
          </p>

          {/* Image */}
          {post.image && (
            <div className="mb-4 overflow-hidden rounded-lg">
              <img src={post.image} alt="" className="max-h-[400px] w-full object-cover" />
            </div>
          )}

          {/* Actions row */}
          <div className="mb-5 flex items-center gap-1 border-b border-[#343536] pb-4">
            {/* Vote */}
            <div className="flex items-center gap-1 rounded-full bg-[#272729] px-2 py-1">
              <button
                onClick={() => setVoted(v => v === 'up' ? null : 'up')}
                className={`flex items-center justify-center rounded text-base transition-colors ${
                  voted === 'up' ? 'text-[#ff4500]' : 'text-[#818384] hover:text-[#ff4500]'
                }`}
              >
                <CaretUpFilled />
              </button>
              <span className={`min-w-[20px] text-center text-xs font-bold ${
                voted === 'up' ? 'text-[#ff4500]' : voted === 'down' ? 'text-blue-400' : 'text-[#d7dadc]'
              }`}>
                {count}
              </span>
              <button
                onClick={() => setVoted(v => v === 'down' ? null : 'down')}
                className={`flex items-center justify-center rounded text-base transition-colors ${
                  voted === 'down' ? 'text-blue-400' : 'text-[#818384] hover:text-blue-400'
                }`}
              >
                <CaretDownFilled />
              </button>
            </div>

            <button className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
              <MessageOutlined /> {post.comments} Bình luận
            </button>
            <button className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
              <ShareAltOutlined /> Chia sẻ
            </button>
            <button className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
              <BookOutlined /> Lưu
            </button>
          </div>

          {/* Comments section */}
          <div>
            <h4 className="m-0 mb-4 text-sm font-bold text-[#d7dadc]">Bình luận</h4>
            <div className="flex flex-col items-center gap-2 rounded-lg border border-dashed border-[#343536] py-10 text-center">
              <MessageOutlined className="text-2xl text-[#818384]" />
              <p className="m-0 text-sm text-[#818384]">Chưa có bình luận nào</p>
              <p className="m-0 text-xs text-[#818384]">Hãy là người đầu tiên bình luận!</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

/* ═════════════════════════ POST CARD ════════════════════════ */

const PostCard = ({ post: initialPost, onOpen }) => {
  const [voted, setVoted] = useState(initialPost.voted);
  const count =
    voted === 'up' ? initialPost.votes + 1 :
    voted === 'down' ? initialPost.votes - 1 :
    initialPost.votes;

  return (
    <div className="rounded-xl border border-[#343536] bg-[#1e1e1f] px-4 pt-3 pb-2 transition-colors hover:border-[#525253]">

      {/* Meta row: community icon + name + time | Join */}
      <div className="mb-2 flex items-center justify-between">
        <div className="flex items-center gap-2 text-xs text-[#818384]">
          <div className={`flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full ${initialPost.communityColor} text-[10px] text-white`}>
            <GlobalOutlined />
          </div>
          <span className="cursor-pointer font-semibold text-[#d7dadc] hover:underline">{initialPost.community}</span>
          <span>·</span>
          <span>{initialPost.timeAgo}</span>
          <span>·</span>
          <span className="cursor-pointer hover:underline">{initialPost.author}</span>
        </div>
        <button className="rounded-full border border-[#818384] px-3.5 py-1 text-xs font-bold text-[#d7dadc] hover:border-white hover:text-white">
          Tham gia
        </button>
      </div>

      {/* Title */}
      <h2
        onClick={onOpen}
        className="m-0 mb-2 cursor-pointer text-[15px] font-semibold leading-snug text-white hover:text-[#ff4500]"
      >
        {initialPost.title}
      </h2>

      {/* Excerpt */}
      <p className="m-0 mb-3 line-clamp-3 text-sm leading-relaxed text-[#9a9a9b]">
        {initialPost.excerpt}
      </p>

      {/* Image */}
      {initialPost.image && (
        <div className="mb-3 overflow-hidden rounded-xl">
          <img src={initialPost.image} alt="" className="max-h-[400px] w-full object-cover" />
        </div>
      )}

      {/* Action row */}
      <div className="flex items-center gap-1">
        {/* Horizontal vote pill */}
        <div className={`flex items-center gap-1 rounded-full px-2 py-1 text-xs font-bold ${
          voted === 'up' ? 'bg-[#ff4500]/15' : voted === 'down' ? 'bg-blue-500/15' : 'bg-[#272729]'
        }`}>
          <button
            onClick={() => setVoted(v => v === 'up' ? null : 'up')}
            className={`flex items-center justify-center transition-colors ${voted === 'up' ? 'text-[#ff4500]' : 'text-[#818384] hover:text-[#ff4500]'}`}
          >
            <CaretUpFilled />
          </button>
          <span className={`min-w-[24px] text-center ${voted === 'up' ? 'text-[#ff4500]' : voted === 'down' ? 'text-blue-400' : 'text-[#d7dadc]'}`}>
            {count}
          </span>
          <button
            onClick={() => setVoted(v => v === 'down' ? null : 'down')}
            className={`flex items-center justify-center transition-colors ${voted === 'down' ? 'text-blue-400' : 'text-[#818384] hover:text-blue-400'}`}
          >
            <CaretDownFilled />
          </button>
        </div>

        <button
          onClick={onOpen}
          className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]"
        >
          <MessageOutlined /> {initialPost.comments} Bình luận
        </button>
        <button className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
          <ShareAltOutlined /> Chia sẻ
        </button>
        <button className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
          <BookOutlined /> Lưu
        </button>
        <button className="ml-auto flex h-7 w-7 items-center justify-center rounded-full text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
          <EllipsisOutlined />
        </button>
      </div>
    </div>
  );
};

/* ═════════════════════════ MAIN PAGE ════════════════════════ */

const FILTER_TABS = [
  { key: 'hot', icon: <FireOutlined />,       label: 'Hot' },
  { key: 'new', icon: <ClockCircleOutlined />, label: 'Mới' },
];

export const UserForum = () => {
  const dispatch = useDispatch();
  const { posts: reduxPosts, subforums, categories: reduxCategories, activeFilter, loading, submitting } =
    useSelector((state) => state.forum);
  const { user } = useSelector((state) => state.auth);

  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showSubforumModal, setShowSubforumModal] = useState(false);
  const [selectedPost, setSelectedPost] = useState(null);
  const [defaultCommunity, setDefaultCommunity] = useState(null);

  // Map backend data → display format; fallback về mock data nếu API chưa sẵn sàng
  const posts = reduxPosts.length > 0 ? reduxPosts : POSTS;
  const communities = subforums.length > 0
    ? subforums.map(mapSubforum)
    : COMMUNITIES;
  const displayCategories = reduxCategories.length > 0
    ? reduxCategories.map(mapCategory)
    : CATEGORIES;

  // Load dữ liệu khi mount
  useEffect(() => {
    dispatch(fetchPosts(activeFilter));
    dispatch(fetchSubforums());
    dispatch(fetchCategories());
    if (!user) dispatch(fetchProfile());
  }, [dispatch, activeFilter]);

  const handleFilterChange = (key) => {
    dispatch(setFilter(key));
  };

  const handleCreatePost = async (postData) => {
    try {
      // Gửi đúng theo PostRequest DTO: subForumId, authorId, title, content
      await dispatch(createPost({ ...postData, authorId: user?.id })).unwrap();
      setShowCreateModal(false);
      setDefaultCommunity(null);
    } catch {
      // lỗi đã được lưu vào state.forum.error
    }
  };

  const handleCreateSubforum = async (subData) => {
    try {
      await dispatch(createSubforum(subData)).unwrap();
      setDefaultCommunity(`f/${subData.name}`);
      setShowSubforumModal(false);
    } catch {
      // lỗi đã được lưu vào state.forum.error
    }
  };

  const handleVote = (id, voteType) => {
    dispatch(votePost({ id, voteType }));
  };

  return (
    <div className="min-h-screen bg-[#1a1a1b]">
      <Navbar onCreatePost={() => setShowCreateModal(true)} />

      <div className="flex w-full gap-6 px-8 py-5">
        <LeftSidebar categories={displayCategories} />

        <main className="flex min-w-0 flex-1 flex-col gap-3 px-2">
          <div className="flex items-center gap-1 rounded-lg border border-[#343536] bg-[#1e1e1f] px-2 py-2">
            {FILTER_TABS.map(({ key, icon, label }) => (
              <button
                key={key}
                onClick={() => handleFilterChange(key)}
                className={`flex items-center gap-1.5 rounded-full px-4 py-1.5 text-sm font-bold transition-colors ${
                  activeFilter === key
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

          {loading ? (
            <div className="flex flex-col gap-2">
              {[1, 2, 3].map((i) => (
                <div key={i} className="h-36 animate-pulse rounded-xl bg-[#1e1e1f]" />
              ))}
            </div>
          ) : (
            <div className="flex flex-col gap-2">
              {posts.map(post => (
                <PostCard
                  key={post.id}
                  post={post}
                  onOpen={() => setSelectedPost(post)}
                  onVote={handleVote}
                />
              ))}
            </div>
          )}
        </main>

        <RightSidebar />
      </div>

      {showCreateModal && (
        <CreatePostModal
          onClose={() => { setShowCreateModal(false); setDefaultCommunity(null); }}
          onOpenCreateSubforum={() => setShowSubforumModal(true)}
          communities={communities}
          onSubmit={handleCreatePost}
          defaultCommunity={defaultCommunity}
          submitting={submitting}
        />
      )}
      {showSubforumModal && (
        <CreateSubforumModal
          onClose={() => setShowSubforumModal(false)}
          onSubmit={handleCreateSubforum}
          categories={reduxCategories}
          submitting={submitting}
        />
      )}
      {selectedPost && <PostDetailModal post={selectedPost} onClose={() => setSelectedPost(null)} />}
    </div>
  );
};
