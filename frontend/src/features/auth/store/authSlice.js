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
        state.token = action.payload.token;
        state.isAuthenticated = true;
        // Lưu token vào Cookie
        Cookies.set("accessToken", action.payload.token, { expires: 7 });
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
      });
  },
});

export const { logout } = authSlice.actions;
export default authSlice.reducer;