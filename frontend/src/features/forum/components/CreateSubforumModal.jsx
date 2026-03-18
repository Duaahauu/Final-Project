import { useState } from 'react';
import { CloseOutlined, TeamOutlined } from '@ant-design/icons';

export const CreateSubforumModal = ({ onClose, onSubmit, categories = [], submitting }) => {
  const [name, setName] = useState('');
  const [desc, setDesc] = useState('');
  const [categoryId, setCategoryId] = useState(null);

  const slug = name.trim().replace(/_/g, '-').toLowerCase();
  const hasCategories = categories.length > 0;
  const canSubmit = name.trim() && (!hasCategories || categoryId != null);

  const handleSubmit = () => {
    if (!canSubmit) return;
    onSubmit({
      name: name.trim(),
      slug,
      description: desc.trim() || undefined,
      categoryId: categoryId ?? undefined,
    });
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 px-4">
      <div className="w-full max-w-lg rounded-xl border border-[#343536] bg-[#1e1e1f] shadow-2xl">
        <div className="flex items-center justify-between border-b border-[#343536] px-5 py-4">
          <div className="flex items-center gap-2">
            <TeamOutlined className="text-[#ff4500]" />
            <h2 className="m-0 text-base font-bold text-white">Tạo Subforum mới</h2>
          </div>
          <button onClick={onClose} className="flex h-8 w-8 items-center justify-center rounded-full text-[#818384] hover:bg-[#2d2d2e] hover:text-white">
            <CloseOutlined />
          </button>
        </div>

        <div className="p-5">
          {hasCategories && (
            <div className="mb-4">
              <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#818384]">Danh mục</label>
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

          <div className="mb-4">
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#818384]">Tên subforum</label>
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

          <div className="mb-4">
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#818384]">Mô tả ngắn</label>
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

          <div className="flex justify-end gap-3">
            <button onClick={onClose} className="rounded-full border border-[#343536] px-5 py-2 text-sm font-bold text-[#d7dadc] hover:border-[#818384] hover:bg-[#2d2d2e]">
              Huỷ
            </button>
            <button
              onClick={handleSubmit}
              disabled={!canSubmit || submitting}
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