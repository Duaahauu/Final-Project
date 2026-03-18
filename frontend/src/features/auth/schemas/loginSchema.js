export const loginRules = {
  email: [
    { required: true, message: 'Vui lòng nhập email!' },
    { type: 'email', message: 'Email không đúng định dạng' },
  ],
  password: [
    { required: true, message: 'Vui lòng nhập mật khẩu!' },
  ],
};