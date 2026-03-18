import { useState } from 'react';
import {
  GlobalOutlined, CloseOutlined, CaretUpFilled, CaretDownFilled,
  MessageOutlined, ShareAltOutlined, BookOutlined,
} from '@ant-design/icons';

export const PostDetailModal = ({ post, onClose }) => {
  const [voted, setVoted] = useState(post.voted);
  const count =
    voted === 'up'   ? post.votes + 1 :
    voted === 'down' ? post.votes - 1 :
    post.votes;

  return (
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
          <div className="mb-3 flex flex-wrap items-center gap-2 text-xs text-[#818384]">
            <div className={`flex h-5 w-5 flex-shrink-0 items-center justify-center rounded-full ${post.communityColor} text-[10px] text-white`}>
              <GlobalOutlined />
            </div>
            <span className="font-medium text-[#d7dadc]">{post.community}</span>
            <span>·</span>
            <span>Posted by <span className="cursor-pointer hover:underline">{post.author}</span></span>
            {post.karma && <span className="rounded-full bg-[#2d2d2e] px-1.5 py-0.5 text-[#d7dadc]">{post.karma}</span>}
            <span>·</span>
            <span>{post.timeAgo}</span>
          </div>

          <h3 className="m-0 mb-3 text-lg font-bold leading-snug text-white">{post.title}</h3>
          <p className="m-0 mb-4 text-sm leading-relaxed text-[#d7dadc]">{post.excerpt}</p>

          {post.image && (
            <div className="mb-4 overflow-hidden rounded-lg">
              <img src={post.image} alt="" className="max-h-[400px] w-full object-cover" />
            </div>
          )}

          <div className="mb-5 flex items-center gap-1 border-b border-[#343536] pb-4">
            <div className="flex items-center gap-1 rounded-full bg-[#272729] px-2 py-1">
              <button
                onClick={() => setVoted(v => v === 'up' ? null : 'up')}
                className={`flex items-center justify-center rounded text-base transition-colors ${voted === 'up' ? 'text-[#ff4500]' : 'text-[#818384] hover:text-[#ff4500]'}`}
              >
                <CaretUpFilled />
              </button>
              <span className={`min-w-[20px] text-center text-xs font-bold ${voted === 'up' ? 'text-[#ff4500]' : voted === 'down' ? 'text-blue-400' : 'text-[#d7dadc]'}`}>
                {count}
              </span>
              <button
                onClick={() => setVoted(v => v === 'down' ? null : 'down')}
                className={`flex items-center justify-center rounded text-base transition-colors ${voted === 'down' ? 'text-blue-400' : 'text-[#818384] hover:text-blue-400'}`}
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