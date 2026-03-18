import { useState } from 'react';
import { FireOutlined, ClockCircleOutlined, FilterOutlined } from '@ant-design/icons';
import { Navbar } from '../components/Navbar';
import { LeftSidebar } from '../components/LeftSidebar';
import { RightSidebar } from '../components/RightSidebar';
import { PostCard } from '../components/PostCard';
import { PostDetailModal } from '../components/PostDetailModal';
import { CreatePostModal } from '../components/CreatePostModal';
import { CreateSubforumModal } from '../components/CreateSubforumModal';
import { useForum } from '../hooks/useForum';

const FILTER_TABS = [
  { key: 'hot', icon: <FireOutlined />,        label: 'Hot' },
  { key: 'new', icon: <ClockCircleOutlined />,  label: 'Mới' },
];

export const ForumPage = () => {
  const {
    posts, communities, displayCategories,
    activeFilter, loading, submitting,
    handleFilterChange, handleCreatePost,
    handleCreateSubforum, handleLogout,
  } = useForum();

  const [showCreateModal, setShowCreateModal]     = useState(false);
  const [showSubforumModal, setShowSubforumModal] = useState(false);
  const [selectedPost, setSelectedPost]           = useState(null);
  const [defaultCommunity, setDefaultCommunity]   = useState(null);

  const onCreatePostSubmit = (postData) => {
    handleCreatePost(postData, () => {
      setShowCreateModal(false);
      setDefaultCommunity(null);
    });
  };

  const onCreateSubforumSubmit = (subData) => {
    handleCreateSubforum(subData, (newLabel) => {
      setDefaultCommunity(newLabel);
      setShowSubforumModal(false);
    });
  };

  return (
    <div className="min-h-screen bg-[#1a1a1b]">
      <Navbar
        onCreatePost={() => setShowCreateModal(true)}
        onLogout={handleLogout}
      />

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
              {[1, 2, 3].map(i => (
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
          onSubmit={onCreatePostSubmit}
          defaultCommunity={defaultCommunity}
          submitting={submitting}
        />
      )}
      {showSubforumModal && (
        <CreateSubforumModal
          onClose={() => setShowSubforumModal(false)}
          onSubmit={onCreateSubforumSubmit}
          categories={displayCategories}
          submitting={submitting}
        />
      )}
      {selectedPost && (
        <PostDetailModal
          post={selectedPost}
          onClose={() => setSelectedPost(null)}
        />
      )}
    </div>
  );
};