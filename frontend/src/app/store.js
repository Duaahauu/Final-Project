import { configureStore } from '@reduxjs/toolkit';
import authReducer from '../features/auth/store/authSlice';
import forumReducer from '../features/forum/stores/forumSlice';

export const store = configureStore({
  reducer: {
    auth: authReducer,
    forum: forumReducer,
  },
});