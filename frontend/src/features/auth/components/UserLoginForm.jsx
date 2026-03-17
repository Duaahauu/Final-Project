import { useDispatch, useSelector } from 'react-redux';
import {
  Form, Input, Button, Typography, Alert,
  ConfigProvider, Card,
} from 'antd';
import { MailOutlined, LockOutlined, ArrowLeftOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { loginThunk, fetchProfile } from '../store/authSlice';

const { Title, Text } = Typography;

const theme = {
  token: {
    fontFamily: "'Inter', -apple-system, BlinkMacSystemFont, sans-serif",
    colorPrimary: '#e84a1a',
    borderRadius: 10,
    controlHeight: 46,
  },
  components: {
    Input: {
      colorBorder: '#ead8ce',
      colorBgContainer: '#ffffff',
      hoverBorderColor: '#e84a1a',
      activeBorderColor: '#e84a1a',
      activeShadow: '0 0 0 3px rgba(232, 74, 26, 0.1)',
      paddingInline: 14,
    },
    Button: {
      colorPrimary: '#1a1a1a',
      colorPrimaryHover: '#2e2e2e',
      colorPrimaryActive: '#333333',
      primaryShadow: 'none',
      fontWeight: 600,
    },
    Form: {
      itemMarginBottom: 16,
    },
  },
};

const cardStyle = {
  width: '85%',
  maxWidth: 520,
  borderRadius: 24,
  background: 'rgba(255, 255, 255, 0.92)',
  backdropFilter: 'blur(20px)',
  WebkitBackdropFilter: 'blur(20px)',
  border: '1px solid rgba(255, 255, 255, 0.95)',
  boxShadow: '0 12px 48px rgba(200, 80, 20, 0.1), 0 2px 8px rgba(0,0,0,0.04)',
};

const labelStyle = {
  display: 'flex',
  alignItems: 'center',
  gap: 6,
  fontSize: 13,
  fontWeight: 600,
  color: '#2a2a2a',
};

export const UserLoginForm = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { loading, error } = useSelector((state) => state.auth);

  const onFinish = async (values) => {
    try {
      await dispatch(loginThunk(values)).unwrap();
      await dispatch(fetchProfile()).unwrap();
      navigate('/forum');
    } catch {
      // lỗi đã được xử lý trong Redux state (error)
    }
  };

  return (
    <ConfigProvider theme={theme}>
      <Card style={cardStyle} styles={{ body: { padding: '48px 52px 44px' } }}>
        <Text style={{ fontSize: 13, fontWeight: 600, color: '#e84a1a', display: 'block', textAlign: 'center', marginBottom: 10 }}>
          👋 Chào mừng trở lại!
        </Text>
        <Title level={2} style={{ fontSize: 30, fontWeight: 700, color: '#1a1a1a', margin: '0 0 6px', lineHeight: 1.2, textAlign: 'center' }}>
          Đăng nhập
        </Title>
        <Text style={{ fontSize: 13, color: '#8c8c8c', display: 'block', textAlign: 'center', marginBottom: 24, lineHeight: 1.5 }}>
          Nhập thông tin tài khoản của bạn để tiếp tục
        </Text>

        <Form onFinish={onFinish} layout="vertical">
          <Form.Item
            label={<span style={labelStyle}><MailOutlined style={{ color: '#888' }} /> Email / Username</span>}
            name="email"
            rules={[{ required: true, message: 'Vui lòng nhập email!' }]}
          >
            <Input placeholder="you@example.com" />
          </Form.Item>

          <Form.Item
            label={<span style={labelStyle}><LockOutlined style={{ color: '#888' }} /> Mật khẩu</span>}
            name="password"
            rules={[{ required: true, message: 'Vui lòng nhập mật khẩu!' }]}
          >
            <Input.Password placeholder="••••••••" />
          </Form.Item>

          {error && (
            <Alert
              message={error}
              type="error"
              showIcon
              style={{ marginBottom: 14, borderRadius: 8, fontSize: 13 }}
            />
          )}

          <Button
            type="primary"
            htmlType="submit"
            block
            loading={loading}
            className="auth-btn"
            style={{ height: 48, marginTop: 4, letterSpacing: '0.3px', fontSize: 15 }}
          >
            Đăng nhập →
          </Button>

          <Text style={{ display: 'block', textAlign: 'center', marginTop: 18, fontSize: 13, color: '#888' }}>
            Chưa có tài khoản?{' '}
            <Link to="/register" style={{ color: '#e84a1a', fontWeight: 600, textDecoration: 'none' }}>
              Đăng ký ngay
            </Link>
          </Text>
          <Text style={{ display: 'block', textAlign: 'center', marginTop: 10, fontSize: 13 }}>
            <Link to="/" style={{ display: 'inline-flex', alignItems: 'center', gap: 5, color: '#8c8c8c', textDecoration: 'none' }}>
              <ArrowLeftOutlined /> Quay lại trang chủ
            </Link>
          </Text>
        </Form>
      </Card>
    </ConfigProvider>
  );
};
      