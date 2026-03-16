import { useState } from 'react';
import {
  Form, Input, Button, Typography, Alert, Checkbox,
  Row, Col, ConfigProvider, Card, message as antMessage,
} from 'antd';
import { UserOutlined, MailOutlined, LockOutlined } from '@ant-design/icons';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate, Link } from 'react-router-dom';
import { registerUser } from '../store/authSlice';

const { Title, Text } = Typography;

const theme = {
  token: {
    fontFamily: "'Inter', -apple-system, BlinkMacSystemFont, sans-serif",
    colorPrimary: '#e84a1a',
    borderRadius: 10,
    controlHeight: 40,
  },
  components: {
    Input: {
      colorBorder: '#ead8ce',
      colorBgContainer: '#ffffff',
      hoverBorderColor: '#e84a1a',
      activeBorderColor: '#e84a1a',
      activeShadow: '0 0 0 3px rgba(232, 74, 26, 0.1)',
      paddingInline: 12,
    },
    Button: {
      colorPrimary: '#1a1a1a',
      colorPrimaryHover: '#2e2e2e',
      colorPrimaryActive: '#333333',
      primaryShadow: 'none',
      fontWeight: 600,
    },
    Form: {
      itemMarginBottom: 10,
    },
  },
};

const cardStyle = {
  width: '88%',
  maxWidth: 520,
  borderRadius: 20,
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

const strengthColors = ['', '#ff4d4f', '#faad14', '#a0d911', '#52c41a'];

const getStrength = (pw) => {
  if (!pw) return 0;
  let s = 0;
  if (pw.length >= 8) s++;
  if (/[A-Z]/.test(pw)) s++;
  if (/[0-9]/.test(pw)) s++;
  if (/[^A-Za-z0-9]/.test(pw)) s++;
  return s;
};

export const UserRegisterForm = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { loading, error } = useSelector((state) => state.auth);
  const [strength, setStrength] = useState(0);
  const [messageApi, contextHolder] = antMessage.useMessage();

  const onFinish = async (values) => {
    const result = await dispatch(registerUser(values));
    if (registerUser.fulfilled.match(result)) {
      messageApi.success('Đăng ký thành công! Hãy đăng nhập nhé.');
      navigate('/login');
    }
  };

  return (
    <ConfigProvider theme={theme}>
      {contextHolder}
      <Card style={cardStyle} styles={{ body: { padding: '24px 40px 20px' } }}>
        <Text style={{ fontSize: 12, fontWeight: 600, color: '#e84a1a', display: 'block', textAlign: 'center', marginBottom: 4 }}>
          ✨ Tham gia ngay hôm nay!
        </Text>
        <Title level={2} style={{ fontSize: 24, fontWeight: 700, color: '#1a1a1a', margin: '0 0 4px', lineHeight: 1.2, textAlign: 'center' }}>
          Tạo tài khoản
        </Title>
        <Text style={{ fontSize: 12, color: '#8c8c8c', display: 'block', textAlign: 'center', marginBottom: 16, lineHeight: 1.5 }}>
          Điền thông tin bên dưới để bắt đầu
        </Text>

        <Form onFinish={onFinish} layout="vertical">
          <Row gutter={12}>
            <Col span={12}>
              <Form.Item
                label={<span style={labelStyle}><UserOutlined style={{ color: '#888' }} /> Họ</span>}
                name="lastName"
                rules={[{ required: true, message: 'Không được để trống' }]}
              >
                <Input placeholder="Nguyễn" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                label={<span style={labelStyle}><UserOutlined style={{ color: '#888' }} /> Tên</span>}
                name="firstName"
                rules={[{ required: true, message: 'Không được để trống' }]}
              >
                <Input placeholder="Minh Tuấn" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            label={<span style={labelStyle}><UserOutlined style={{ color: '#888' }} /> Username</span>}
            name="username"
            rules={[
              { required: true, message: 'Vui lòng nhập username' },
              { min: 3, message: 'Username quá ngắn' },
            ]}
          >
            <Input placeholder="minhtuan99" />
          </Form.Item>

          <Form.Item
            label={<span style={labelStyle}><MailOutlined style={{ color: '#888' }} /> Email</span>}
            name="email"
            rules={[
              { required: true, message: 'Vui lòng nhập email' },
              { type: 'email', message: 'Email không đúng định dạng' },
            ]}
          >
            <Input placeholder="you@example.com" />
          </Form.Item>

          <Form.Item
            label={<span style={labelStyle}><LockOutlined style={{ color: '#888' }} /> Mật khẩu</span>}
            name="password"
            rules={[
              { required: true, message: 'Vui lòng nhập mật khẩu' },
              { min: 8, message: 'Mật khẩu phải từ 8 ký tự' },
            ]}
          >
            <Input.Password
              placeholder="••••••••"
              onChange={(e) => setStrength(getStrength(e.target.value))}
            />
          </Form.Item>

          {/* Password strength bars */}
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
            rules={[
              { required: true, message: 'Vui lòng xác nhận mật khẩu' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('password') === value) return Promise.resolve();
                  return Promise.reject(new Error('Mật khẩu không khớp!'));
                },
              }),
            ]}
          >
            <Input.Password placeholder="Nhập lại mật khẩu" />
          </Form.Item>

          <Form.Item
            name="agreement"
            valuePropName="checked"
            rules={[{
              validator: (_, value) =>
                value ? Promise.resolve() : Promise.reject(new Error('Bạn phải đồng ý với điều khoản')),
            }]}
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
