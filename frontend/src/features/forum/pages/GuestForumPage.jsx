import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FireOutlined, ClockCircleOutlined, FilterOutlined } from '@ant-design/icons';
import { GuestNavbar } from '../components/GuestNavbar';
import { LeftSidebar } from '../components/LeftSidebar';
import { RightSidebar } from '../components/RightSidebar';
import { GuestPostCard } from '../components/GuestPostCard';
import { GuestPostDetailModal } from '../components/GuestPostDetailModal';
import { LoginPrompt } from '../components/LoginPrompt';
import { useAuthGate } from '../hooks/useAuthGate';
import { POSTS, CATEGORIES } from '../constants/mockData';

const FILTER_TABS = [
  { key: 'hot', icon: <FireOutlined />,        label: 'Hot' },
  { key: 'new', icon: <ClockCircleOutlined />,  label: 'Mới' },
];

export const GuestForumPage = () => {
  const navigate = useNavigate();
  const requireAuth = useAuthGate();

  const [activeTab, setActiveTab]       = useState('hot');
  const [showPrompt, setShowPrompt]     = useState(false);
  const [selectedPost, setSelectedPost] = useState(null);

  const handleGate = () => setShowPrompt(true);

  return (
    <div className="min-h-screen bg-[#1a1a1b]">
      <GuestNavbar />

      <div className="flex w-full gap-6 px-8 py-5">
        <LeftSidebar categories={CATEGORIES} onGate={handleGate} />

        <main className="flex min-w-0 flex-1 flex-col gap-3 px-2">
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

      {showPrompt && (
        <LoginPrompt
          onClose={() => setShowPrompt(false)}
          onLogin={() => navigate('/login')}
          onRegister={() => navigate('/register')}
        />
      )}

      {selectedPost && (
        <GuestPostDetailModal
          post={selectedPost}
          onClose={() => setSelectedPost(null)}
          onGate={() => { setSelectedPost(null); setShowPrompt(true); }}
        />
      )}
    </div>
  );
};