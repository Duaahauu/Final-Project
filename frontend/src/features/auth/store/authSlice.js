import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { userapi } from "../api/userapi";
import Cookies from "js-cookie"; // Import thư viện cookie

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

// Xử lý đăng nhập:
export const loginThunk = createAsyncThunk(
  "auth/login",
  async (credentials, { rejectWithValue }) => {
    try {
      const data = await userapi.login(credentials);
      return data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data?.message || "Đăng nhập thất bại"
      );
    }
  }
);

const authSlice = createSlice({
  name: "auth",
  initialState: {
    user: null,
    token: Cookies.get("accessToken") || null,
    isAuthenticated: !!Cookies.get("accessToken"),
    loading: false,
    error: null,
  },
  reducers: {
    logout(state) {
      state.user = null;
      state.token = null;
      state.isAuthenticated = false;
      // Xóa cookie khi logout
      Cookies.remove("accessToken");
    },
  },
  extraReducers: (builder) => {
    builder
      // LOGIN
      .addCase(loginThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(loginThunk.fulfilled, (state, action) => {
        state.loading = false;
        const token =
          action.payload.token ||
          action.payload.accessToken ||
          action.payload.data?.token ||
          action.payload.data?.accessToken;
        state.token = token;
        state.isAuthenticated = true;
        if (token) {
          Cookies.set("accessToken", token, { expires: 7 });
          // Decode JWT để lấy user ID ngay (Spring Security dùng "sub" = userId)
          try {
            const jwtPayload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
            if (jwtPayload.sub != null) {
              state.user = { id: Number(jwtPayload.sub) };
            }
          } catch { /* ignore nếu decode lỗi */ }
        }
        // Override bằng full user data nếu login response có sẵn
        const user = action.payload.user || action.payload.data?.user || null;
        if (user) state.user = user;
      })
      .addCase(loginThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      
      // REGISTER (Bổ sung thêm để quản lý loading khi đăng ký)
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

      // FETCH PROFILE — handle flat { id, ... } hoặc wrapped { data: { id, ... } }
      .addCase(fetchProfile.fulfilled, (state, action) => {
        const payload = action.payload;
        state.user = payload?.id != null ? payload : (payload?.data ?? payload);
      });
  },
});

export const { logout } = authSlice.actions;
export default authSlice.reducer;