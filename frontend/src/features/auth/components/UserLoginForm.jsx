import {
  Form, Input, Button, Typography, Alert,
  ConfigProvider, Card,
} from 'antd';
import { MailOutlined, LockOutlined, ArrowLeftOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { useLogin } from '../hooks/useLogin';
import { loginTheme, loginCardStyle, labelStyle } from '../constants/authStyles';
import { loginRules } from '../schemas/loginSchema';

const { Title, Text } = Typography;

export const UserLoginForm = () => {
  const { login, loading, error } = useLogin();

  return (
    <ConfigProvider theme={loginTheme}>
      <Card style={loginCardStyle} styles={{ body: { padding: '48px 52px 44px' } }}>
        <Text style={{ fontSize: 13, fontWeight: 600, color: '#e84a1a', display: 'block', textAlign: 'center', marginBottom: 10 }}>
          👋 Chào mừng trở lại!
        </Text>
        <Title level={2} style={{ fontSize: 30, fontWeight: 700, color: '#1a1a1a', margin: '0 0 6px', lineHeight: 1.2, textAlign: 'center' }}>
          Đăng nhập
        </Title>
        <Text style={{ fontSize: 13, color: '#8c8c8c', display: 'block', textAlign: 'center', marginBottom: 24, lineHeight: 1.5 }}>
          Nhập thông tin tài khoản của bạn để tiếp tục
        </Text>

        <Form onFinish={login} layout="vertical">
          <Form.Item
            label={<span style={labelStyle}><MailOutlined style={{ color: '#888' }} /> Email</span>}
            name="email"
            rules={loginRules.email}
          >
            <Input placeholder="you@example.com" />
          </Form.Item>

          <Form.Item
            label={<span style={labelStyle}><LockOutlined style={{ color: '#888' }} /> Mật khẩu</span>}
            name="password"
            rules={loginRules.password}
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