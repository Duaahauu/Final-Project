import { useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { message as antMessage } from 'antd';
import { registerUser } from '../store/authSlice';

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

export const useRegister = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { loading, error } = useSelector((state) => state.auth);
  const [strength, setStrength] = useState(0);
  const [messageApi, contextHolder] = antMessage.useMessage();

  const register = async (values) => {
    const result = await dispatch(registerUser(values));
    if (registerUser.fulfilled.match(result)) {
      messageApi.success('Đăng ký thành công! Hãy đăng nhập nhé.');
      navigate('/login');
    }
  };

  const onPasswordChange = (e) => {
    setStrength(getStrength(e.target.value));
  };

  return {
    register,
    loading,
    error,
    strength,
    strengthColors,
    onPasswordChange,
    contextHolder,
  };
};