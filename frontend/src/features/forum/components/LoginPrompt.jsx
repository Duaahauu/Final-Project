import { CloseOutlined, LockOutlined } from '@ant-design/icons';

export const LoginPrompt = ({ onClose, onLogin, onRegister }) => (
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