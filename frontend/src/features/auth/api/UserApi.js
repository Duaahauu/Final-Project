import axiosInstance from '../../../services/axios';

export const userapi = {
    login: async (credentials) => {
        // 'credentials' thường là object { email, password } từ form
        const response = await axiosInstance.post('/auth/login', credentials);
        
        return response.data;
    },

    // Bạn có thể thêm luôn hàm lấy profile nếu Backend có hỗ trợ
    getProfile: async () => {
        const response = await axiosInstance.get('/auth/me');
        return response.data;
    }
};