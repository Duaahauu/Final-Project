import { useDispatch, useSelector } from 'react-redux';
import { Form, Input, Button, message } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';

import { loginThunk } from '../store/authSlice';

import './UserLoginForm.css';

export const UserLoginForm = () => {
  const dispatch = useDispatch();
  const { loading } = useSelector((state) => state.auth);

  const onFinish = (values) => {
    dispatch(loginThunk(values)).then((result) => {
      if (loginThunk.fulfilled.match(result)) {
        message.success('Đăng nhập thành công!');
      } else {
        message.error(result.payload || 'Đăng nhập thất bại. Kiểm tra lại thông tin nhé!');
      }
    });
  };

  return (
    <Form onFinish={onFinish} layout="vertical" size="large" className="login-form-container">
      <Form.Item
        name="email"
        rules={[{ required: true, message: 'Vui lòng nhập email!' }]}
      >
        <Input prefix={<UserOutlined />} placeholder="Email" />
      </Form.Item>

      <Form.Item
        name="password"
        rules={[{ required: true, message: 'Vui lòng nhập mật khẩu!' }]}
      >
        <Input.Password prefix={<LockOutlined />} placeholder="Mật khẩu" />
      </Form.Item>

      <Form.Item>
        <Button
          type="primary"
          htmlType="submit"
          loading={loading}
          className="login-button"
        >
          Đăng nhập
        </Button>
      </Form.Item>
    </Form>
  );
};
