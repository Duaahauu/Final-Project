import axiosInstance from '../../../services/axios';

export const userapi = {
    //API của form đăng nhập
    login: async (credentials) => {
        // 'credentials' thường là object { email, password } từ form
        const response = await axiosInstance.post('/auth/login', credentials);
        
        return response.data;
    },

    getProfile: async () => {
        const response = await axiosInstance.get('/auth/me');
        return response.data;
    },

    logout: async () => {
        await axiosInstance.post('/auth/logout');
    },

    //API của form đăng ký:
    register: async (userData) => {
        const response = await axiosInstance.post('/auth/register', userData);
        return response.data;
    },
};

