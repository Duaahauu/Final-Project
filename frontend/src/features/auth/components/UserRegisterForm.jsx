import {
  Form, Input, Button, Typography, Alert, Checkbox,
  Row, Col, ConfigProvider, Card,
} from 'antd';
import { UserOutlined, MailOutlined, LockOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { useRegister } from '../hooks/useRegister';
import { registerTheme, registerCardStyle, labelStyle } from '../constants/authStyles';
import { registerRules } from '../schemas/registerSchema';

const { Title, Text } = Typography;

export const UserRegisterForm = () => {
  const {
    register,
    loading,
    error,
    strength,
    strengthColors,
    onPasswordChange,
    contextHolder,
  } = useRegister();

  return (
    <ConfigProvider theme={registerTheme}>
      {contextHolder}
      <Card style={registerCardStyle} styles={{ body: { padding: '24px 40px 20px' } }}>
        <Text style={{ fontSize: 12, fontWeight: 600, color: '#e84a1a', display: 'block', textAlign: 'center', marginBottom: 4 }}>
          ✨ Tham gia ngay hôm nay!
        </Text>
        <Title level={2} style={{ fontSize: 24, fontWeight: 700, color: '#1a1a1a', margin: '0 0 4px', lineHeight: 1.2, textAlign: 'center' }}>
          Tạo tài khoản
        </Title>
        <Text style={{ fontSize: 12, color: '#8c8c8c', display: 'block', textAlign: 'center', marginBottom: 16, lineHeight: 1.5 }}>
          Điền thông tin bên dưới để bắt đầu
        </Text>

        <Form onFinish={register} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item
                label={<span style={labelStyle}><UserOutlined style={{ color: '#888' }} /> Họ</span>}
                name="lastName"
                rules={registerRules.lastName}
              >
                <Input placeholder="Nguyễn" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                label={<span style={labelStyle}><UserOutlined style={{ color: '#888' }} /> Tên</span>}
                name="firstName"
                rules={registerRules.firstName}
              >
                <Input placeholder="Minh Tuấn" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            label={<span style={labelStyle}><UserOutlined style={{ color: '#888' }} /> Username</span>}
            name="username"
            rules={registerRules.username}
          >
            <Input placeholder="minhtuan99" />
          </Form.Item>

          <Form.Item
            label={<span style={labelStyle}><MailOutlined style={{ color: '#888' }} /> Email</span>}
            name="email"
            rules={registerRules.email}
          >
            <Input placeholder="you@example.com" />
          </Form.Item>

          <Form.Item
            label={<span style={labelStyle}><LockOutlined style={{ color: '#888' }} /> Mật khẩu</span>}
            name="password"
            rules={registerRules.password}
          >
            <Input.Password
              placeholder="••••••••"
              onChange={onPasswordChange}
            />
          </Form.Item>

          <div style={{ display: 'flex', gap: 6, margin: '-4px 0 4px' }}>
            {[1, 2, 3, 4].map((i) => (
              <div
                key={i}
                style={{
                  height: 4,
                  flex: 1,
                  borderRadius: 2,
                  transition: 'background-color 0.3s ease',
                  backgroundColor: i <= strength ? strengthColors[strength] : '#e8e8e8',
                }}
              />
            ))}
          </div>
          <Text style={{ fontSize: 11, color: '#8c8c8c', fontStyle: 'italic', display: 'block', marginBottom: 8 }}>
            Tối thiểu 8 ký tự, có chữ hoa &amp; số
          </Text>

          <Form.Item
            label={<span style={labelStyle}><LockOutlined style={{ color: '#888' }} /> Xác nhận mật khẩu</span>}
            name="confirmPassword"
            dependencies={['password']}
            rules={registerRules.confirmPassword}
          >
            <Input.Password placeholder="Nhập lại mật khẩu" />
          </Form.Item>

          <Form.Item
            name="agreement"
            valuePropName="checked"
            rules={registerRules.agreement}
          >
            <Checkbox>
              <Text style={{ fontSize: 13, color: '#595959' }}>
                Tôi đồng ý với{' '}
                <span style={{ color: '#e84a1a', fontWeight: 500, cursor: 'pointer' }}>Điều khoản sử dụng</span>
                {' '}và{' '}
                <span style={{ color: '#e84a1a', fontWeight: 500, cursor: 'pointer' }}>Chính sách bảo mật</span>
              </Text>
            </Checkbox>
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
            style={{ height: 42, marginTop: 2, letterSpacing: '0.3px', fontSize: 14 }}
          >
            Tạo tài khoản →
          </Button>

          <Text style={{ display: 'block', textAlign: 'center', marginTop: 10, fontSize: 12, color: '#888' }}>
            Đã có tài khoản?{' '}
            <Link to="/login" style={{ color: '#e84a1a', fontWeight: 600, textDecoration: 'none' }}>
              Đăng nhập ngay
            </Link>
          </Text>
        </Form>
      </Card>
    </ConfigProvider>
  );
};