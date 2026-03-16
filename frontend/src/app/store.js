import { configureStore } from '@reduxjs/toolkit';
import authReducer from '../features/auth/store/authSlice';
import forumReducer from '../features/auth/store/forumSlice';

export const store = configureStore({
  reducer: {
    auth: authReducer,
    forum: forumReducer,
  },
});
