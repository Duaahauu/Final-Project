export const registerRules = {
  lastName: [
    { required: true, message: 'Không được để trống' },
  ],
  firstName: [
    { required: true, message: 'Không được để trống' },
  ],
  username: [
    { required: true, message: 'Vui lòng nhập username' },
    { min: 3, message: 'Username quá ngắn' },
  ],
  email: [
    { required: true, message: 'Vui lòng nhập email' },
    { type: 'email', message: 'Email không đúng định dạng' },
  ],
  password: [
    { required: true, message: 'Vui lòng nhập mật khẩu' },
    { min: 8, message: 'Mật khẩu phải từ 8 ký tự' },
  ],
  confirmPassword: [
    { required: true, message: 'Vui lòng xác nhận mật khẩu' },
    ({ getFieldValue }) => ({
      validator(_, value) {
        if (!value || getFieldValue('password') === value) return Promise.resolve();
        return Promise.reject(new Error('Mật khẩu không khớp!'));
      },
    }),
  ],
  agreement: [
    {
      validator: (_, value) =>
        value
          ? Promise.resolve()
          : Promise.reject(new Error('Bạn phải đồng ý với điều khoản')),
    },
  ],
};