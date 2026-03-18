import {
  GlobalOutlined, StarOutlined, ThunderboltOutlined,
  MobileOutlined, RocketOutlined,
  LaptopOutlined, BgColorsOutlined, SolutionOutlined,
} from '@ant-design/icons';

export const COMMUNITIES = [
  { icon: <GlobalOutlined />,      bg: 'bg-green-600',  label: 'f/Backend',  members: '8.2k members' },
  { icon: <StarOutlined />,        bg: 'bg-pink-500',   label: 'f/Frontend', members: '9.5k members' },
  { icon: <ThunderboltOutlined />, bg: 'bg-orange-400', label: 'f/DevOps',   members: '5.3k members' },
  { icon: <MobileOutlined />,      bg: 'bg-yellow-500', label: 'f/Mobile',   members: '6.7k members' },
  { icon: <RocketOutlined />,      bg: 'bg-purple-500', label: 'f/AI_ML',    members: '11.2k members' },
];

export const CATEGORIES = [
  { icon: <LaptopOutlined />,      color: 'text-blue-400',   bg: 'bg-blue-500/20',   label: 'Development' },
  { icon: <BgColorsOutlined />,    color: 'text-pink-400',   bg: 'bg-pink-500/20',   label: 'Design' },
  { icon: <ThunderboltOutlined />, color: 'text-yellow-400', bg: 'bg-yellow-500/20', label: 'Technology' },
  { icon: <SolutionOutlined />,    color: 'text-orange-400', bg: 'bg-orange-500/20', label: 'Career' },
];

export const POSTS = [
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
  {
    id: 4,
    community: 'f/AI_ML', communityColor: 'bg-purple-500',
    author: 'u/aienthusiast', karma: null, timeAgo: '8 giờ trước', badge: null,
    votes: 318, voted: null,
    title: 'Fine-tuning LLaMA 3 trên dữ liệu tiếng Việt — kết quả sau 2 tuần',
    excerpt: 'Sau khi train trên dataset ~50k câu tiếng Việt, mô hình đã cải thiện đáng kể khả năng hiểu ngữ cảnh. Chia sẻ toàn bộ script và kết quả...',
    image: null,
    tags: [],
    comments: 43,
  },
];