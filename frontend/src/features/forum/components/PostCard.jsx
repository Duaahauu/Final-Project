import { useState } from 'react';
import {
  GlobalOutlined, CaretUpFilled, CaretDownFilled,
  MessageOutlined, ShareAltOutlined, BookOutlined, EllipsisOutlined,
} from '@ant-design/icons';

export const PostCard = ({ post: initialPost, onOpen }) => {
  const [voted, setVoted] = useState(initialPost.voted);
  const count =
    voted === 'up'   ? initialPost.votes + 1 :
    voted === 'down' ? initialPost.votes - 1 :
    initialPost.votes;

  return (
    <div className="rounded-xl border border-[#343536] bg-[#1e1e1f] px-4 pt-3 pb-2 transition-colors hover:border-[#525253]">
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

      <h2
        onClick={onOpen}
        className="m-0 mb-2 cursor-pointer text-[15px] font-semibold leading-snug text-white hover:text-[#ff4500]"
      >
        {initialPost.title}
      </h2>

      <p className="m-0 mb-3 line-clamp-3 text-sm leading-relaxed text-[#9a9a9b]">
        {initialPost.excerpt}
      </p>

      {initialPost.image && (
        <div className="mb-3 overflow-hidden rounded-xl">
          <img src={initialPost.image} alt="" className="max-h-[400px] w-full object-cover" />
        </div>
      )}

      <div className="flex items-center gap-1">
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

        <button onClick={onOpen} className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold text-[#818384] transition-colors hover:bg-[#2d2d2e] hover:text-[#d7dadc]">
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