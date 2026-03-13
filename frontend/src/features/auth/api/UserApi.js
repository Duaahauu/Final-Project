import axiousInstance from '../../../services/axios';

export const userAuthApi = {
    login: async (credentials) => {
        //Call API
        const response = await axiousInstance.post('/auth/login', credentials);
        return response.data;
    },
};