import {
  GlobalOutlined, CaretUpFilled, CaretDownFilled,
  MessageOutlined, ShareAltOutlined, BookOutlined, EllipsisOutlined,
} from '@ant-design/icons';

export const GuestPostCard = ({ post, onOpenDetail, onGate }) => (
  <div className="rounded-xl border border-[#343536] bg-[#1e1e1f] px-4 pt-3 pb-2 transition-colors hover:border-[#525253]">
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
      </div>
      <button
        onClick={onGate}
        className="rounded-full border border-[#818384] px-3.5 py-1 text-xs font-bold text-[#d7dadc] hover:border-white hover:text-white"
      >
        Tham gia
      </button>
    </div>

    <h2
      onClick={onOpenDetail}
      className="m-0 mb-2 cursor-pointer text-[15px] font-semibold leading-snug text-white hover:text-[#ff4500]"
    >
      {post.title}
    </h2>

    <p className="m-0 mb-3 line-clamp-3 text-sm leading-relaxed text-[#9a9a9b]">
      {post.excerpt}
    </p>

    {post.image && (
      <div className="mb-3 overflow-hidden rounded-xl">
        <img src={post.image} alt="" className="max-h-[400px] w-full object-cover" />
      </div>
    )}

    <div className="flex items-center gap-1">
      <button
        onClick={onGate}
        className="flex items-center gap-1 rounded-full bg-[#272729] px-3 py-1.5 text-xs font-bold text-[#818384] hover:bg-[#2d2d2e] hover:text-[#d7dadc]"
      >
        <CaretUpFilled />
        <span className="min-w-[24px] text-center text-[#d7dadc]">{post.votes}</span>
        <CaretDownFilled />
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