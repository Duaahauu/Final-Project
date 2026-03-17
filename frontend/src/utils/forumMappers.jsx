import {
  GlobalOutlined,
  StarOutlined,
  ThunderboltOutlined,
  MobileOutlined,
  RocketOutlined,
  TeamOutlined,
  LaptopOutlined,
  BgColorsOutlined,
  SolutionOutlined,
} from '@ant-design/icons';

/* ─── Subforum ─── */

const SUBFORUM_BG_COLORS = [
  'bg-green-600', 'bg-pink-500', 'bg-orange-400', 'bg-yellow-500',
  'bg-purple-500', 'bg-blue-500', 'bg-red-500',   'bg-teal-500',
];

const SUBFORUM_ICONS = [
  <GlobalOutlined />, <StarOutlined />, <ThunderboltOutlined />,
  <MobileOutlined />, <RocketOutlined />, <TeamOutlined />,
];

export function mapSubforum(sub, idx) {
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

/* ─── Category ─── */

const CATEGORY_PRESETS = {
  Development: { icon: <LaptopOutlined />,     color: 'text-blue-400',   bg: 'bg-blue-500/20'   },
  Design:      { icon: <BgColorsOutlined />,    color: 'text-pink-400',   bg: 'bg-pink-500/20'   },
  Technology:  { icon: <ThunderboltOutlined />, color: 'text-yellow-400', bg: 'bg-yellow-500/20' },
  Career:      { icon: <SolutionOutlined />,    color: 'text-orange-400', bg: 'bg-orange-500/20' },
};

const CATEGORY_FALLBACK_COLORS = [
  { color: 'text-blue-400',   bg: 'bg-blue-500/20'   },
  { color: 'text-pink-400',   bg: 'bg-pink-500/20'   },
  { color: 'text-yellow-400', bg: 'bg-yellow-500/20' },
  { color: 'text-orange-400', bg: 'bg-orange-500/20' },
  { color: 'text-green-400',  bg: 'bg-green-500/20'  },
];

export function mapCategory(cat, idx) {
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
