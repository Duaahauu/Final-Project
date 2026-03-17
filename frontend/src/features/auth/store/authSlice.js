import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { userapi } from "../api/userapi";
import { setAxiosToken } from "../../../services/axios";

// Lấy thông tin user hiện tại:
export const fetchProfile = createAsyncThunk(
  "auth/fetchProfile",
  async (_, { rejectWithValue }) => {
    try {
      const data = await userapi.getProfile();
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || "Không thể lấy thông tin user");
    }
  }
);

// Đăng xuất — BE xóa httpOnly cookies server-side:
export const logoutUser = createAsyncThunk(
  "auth/logout",
  async (_, { rejectWithValue }) => {
    try {
      await userapi.logout();
      setAxiosToken(null);
    } catch (error) {
      setAxiosToken(null);
      return rejectWithValue(error.response?.data?.message);
    }
  }
);

// Xử lý đăng nhập:
export const loginThunk = createAsyncThunk(
  "auth/login",
  async (credentials, { rejectWithValue }) => {
    try {
      const data = await userapi.login(credentials);
      setAxiosToken(data?.accessToken ?? null);
      return data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data?.message || "Đăng nhập thất bại"
      );
    }
  }
);

// Xử lý đăng ký:
export const registerUser = createAsyncThunk(
  "auth/register",
  async (userData, { rejectWithValue }) => {
    try {
      const data = await userapi.register(userData);
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || "Đăng ký thất bại");
    }
  }
);

const authSlice = createSlice({
  name: "auth",
  initialState: {
    user: null,
    isAuthenticated: false,
    sessionLoading: true, // true khi app đang check session lần đầu
    loading: false,
    error: null,
  },
  reducers: {
    logout(state) {
      state.user = null;
      state.isAuthenticated = false;
    },
  },
  extraReducers: (builder) => {
    builder
      // LOGIN — server tự set httpOnly cookie, FE chỉ cần đánh dấu đã login
      .addCase(loginThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(loginThunk.fulfilled, (state) => {
        state.loading = false;
        state.isAuthenticated = true;
      })
      .addCase(loginThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })

      // REGISTER
      .addCase(registerUser.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(registerUser.fulfilled, (state) => {
        state.loading = false;
      })
      .addCase(registerUser.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })

      // LOGOUT — xóa state sau khi BE clear cookies
      .addCase(logoutUser.fulfilled, (state) => {
        state.user = null;
        state.isAuthenticated = false;
      })
      .addCase(logoutUser.rejected, (state) => {
        // Dù BE lỗi vẫn clear state FE
        state.user = null;
        state.isAuthenticated = false;
      })

      // FETCH PROFILE — lấy user data sau login, cũng xác nhận session còn hợp lệ
      .addCase(fetchProfile.fulfilled, (state, action) => {
        const payload = action.payload;
        state.user = payload?.id != null ? payload : (payload?.data ?? payload);
        state.isAuthenticated = true;
        state.sessionLoading = false;
      })
      .addCase(fetchProfile.rejected, (state) => {
        state.user = null;
        state.isAuthenticated = false;
        state.sessionLoading = false;
      });
  },
});

export const { logout } = authSlice.actions;
export default authSlice.reducer;
