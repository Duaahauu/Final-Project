import { useState, useRef, useEffect } from 'react';
import {
  SearchOutlined, CloseOutlined, EditOutlined,
  PictureOutlined, LinkOutlined, TeamOutlined,
} from '@ant-design/icons';
import { DownOutlined as ChevronDown } from '@ant-design/icons';

const TABS = [
  { key: 'text',  icon: <EditOutlined />,   label: 'Văn bản' },
  { key: 'image', icon: <PictureOutlined />, label: 'Hình ảnh' },
  { key: 'link',  icon: <LinkOutlined />,    label: 'Liên kết' },
];

export const CreatePostModal = ({ onClose, onOpenCreateSubforum, communities, onSubmit, defaultCommunity, submitting }) => {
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
    onSubmit({ title: title.trim(), content: content.trim(), subForumId: sel?.id ?? null });
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 px-4">
      <div className="w-full max-w-2xl rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
        <div className="flex items-center justify-between border-b border-[#343536] px-5 py-4">
          <h2 className="m-0 text-base font-bold text-white">Tạo bài viết</h2>
          <button onClick={onClose} className="flex h-8 w-8 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white">
            <CloseOutlined />
          </button>
        </div>

        <div className="p-5">
          {/* Subforum picker */}
          <div className="mb-4 flex items-center gap-2">
            <div className="relative flex-1" ref={subRef}>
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
                    <div className="flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-full border border-[#818384] text-[10px] font-bold text-[#818384]">f/</div>
                  )}
                  <span className={selected ? 'text-white' : 'text-[#d7dadc]'}>
                    {selected ? selected.label : 'Chọn subforum'}
                  </span>
                  <ChevronDown className="text-[10px] text-[#818384]" />
                </button>
              )}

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

              {showCommunity && (
                <div className="absolute left-0 top-full z-20 mt-1 w-full overflow-hidden rounded-lg border border-[#343536] bg-[#1a1a1b] shadow-2xl">
                  <div className="max-h-52 overflow-y-auto py-1">
                    {filtered.length > 0 ? filtered.map(({ icon, bg, label, members }) => (
                      <button
                        key={label}
                        onClick={() => { setCommunity(label); setShowCommunity(false); setSearchSub(''); }}
                        className={`flex w-full items-center gap-2.5 px-3 py-2.5 text-sm transition-colors hover:bg-[#2d2d2e] ${community === label ? 'bg-[#2d2d2e]' : ''}`}
                      >
                        <div className={`flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-full ${bg} text-xs text-white`}>{icon}</div>
                        <div className="text-left">
                          <p className="m-0 font-medium text-white">{label}</p>
                          <p className="m-0 text-xs text-[#818384]">{members}</p>
                        </div>
                        {community === label && <span className="ml-auto text-[#ff4500]">✓</span>}
                      </button>
                    )) : (
                      <p className="px-4 py-3 text-center text-sm text-[#818384]">Không tìm thấy subforum</p>
                    )}
                  </div>
                </div>
              )}
            </div>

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
                className={`flex flex-1 items-center justify-center gap-1.5 rounded-md py-2 text-sm font-bold transition-colors ${tab === key ? 'bg-[#1e1e1f] text-white shadow' : 'text-[#818384] hover:text-[#d7dadc]'}`}
              >
                {icon} {label}
              </button>
            ))}
          </div>

          <input
            type="text"
            placeholder="Tiêu đề bài viết..."
            value={title}
            onChange={e => setTitle(e.target.value)}
            maxLength={300}
            className="mb-3 w-full rounded-lg border border-[#343536] bg-[#272729] px-4 py-3 text-sm text-white outline-none placeholder:text-[#818384] focus:border-[#818384]"
          />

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
              <button className="rounded-full border border-[#ff4500] px-4 py-1.5 text-sm font-bold text-[#ff4500] hover:bg-[#ff4500]/10">Chọn ảnh</button>
            </div>
          )}
          {tab === 'link' && (
            <input
              type="url"
              placeholder="https://..."
              className="mb-3 w-full rounded-lg border border-[#343536] bg-[#272729] px-4 py-3 text-sm text-white outline-none placeholder:text-[#818384] focus:border-[#818384]"
            />
          )}

          <div className="flex justify-end gap-3 pt-2">
            <button onClick={onClose} className="rounded-full border border-[#343536] px-5 py-2 text-sm font-bold text-[#d7dadc] hover:border-[#818384] hover:bg-[#2d2d2e]">
              Huỷ
            </button>
            <button
              onClick={handleSubmit}
              disabled={!title.trim() || !community || submitting}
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