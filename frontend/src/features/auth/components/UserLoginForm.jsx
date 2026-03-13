import { useState } from 'react';
import { Form, Input, Button, message } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';

import { userApi } from '../api/userapi'; 

import './UserLoginForm.css'; 

export const UserLoginForm = () => {
  const [loading, setLoading] = useState(false);

  const onFinish = async (values) => {
    try {
      setLoading(true);
      const data = await userApi.login(values);
      localStorage.setItem('accessToken', data.token); 
      message.success('Đăng nhập thành công!');
    } catch {
      message.error('Đăng nhập thất bại. Kiểm tra lại thông tin nhé!');
    } finally {
      setLoading(false);
    }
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