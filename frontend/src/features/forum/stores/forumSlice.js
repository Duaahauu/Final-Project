import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { forumApi } from '../api/forumApi';

// ── POSTS ────────────────────────────────────────────────────────────────

export const fetchPosts = createAsyncThunk(
  'forum/fetchPosts',
  async (filter = 'hot', { rejectWithValue }) => {
    try {
      const data = await forumApi.getPosts(filter);
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Không thể tải bài viết');
    }
  }
);

export const createPost = createAsyncThunk(
  'forum/createPost',
  async (postData, { rejectWithValue }) => {
    try {
      const data = await forumApi.createPost(postData);
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Đăng bài thất bại');
    }
  }
);

export const votePost = createAsyncThunk(
  'forum/votePost',
  async ({ id, voteType }, { rejectWithValue }) => {
    try {
      const data = await forumApi.votePost(id, voteType);
      return { id, voteType, ...data };
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Vote thất bại');
    }
  }
);

// ── CATEGORIES ───────────────────────────────────────────────────────────────

export const fetchCategories = createAsyncThunk(
  'forum/fetchCategories',
  async (_, { rejectWithValue }) => {
    try {
      const data = await forumApi.getCategories();
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Không thể tải categories');
    }
  }
);

// ── SUBFORUMS ────────────────────────────────────────────────────────────

export const fetchSubforums = createAsyncThunk(
  'forum/fetchSubforums',
  async (_, { rejectWithValue }) => {
    try {
      const data = await forumApi.getSubforums();
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Không thể tải subforum');
    }
  }
);

export const createSubforum = createAsyncThunk(
  'forum/createSubforum',
  async (subforumData, { rejectWithValue }) => {
    try {
      const data = await forumApi.createSubforum(subforumData);
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Tạo subforum thất bại');
    }
  }
);

// ── COMMENTS ─────────────────────────────────────────────────────────────

export const fetchComments = createAsyncThunk(
  'forum/fetchComments',
  async (postId, { rejectWithValue }) => {
    try {
      const data = await forumApi.getComments(postId);
      return { postId, comments: data };
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Không thể tải bình luận');
    }
  }
);

export const createComment = createAsyncThunk(
  'forum/createComment',
  async ({ postId, content }, { rejectWithValue }) => {
    try {
      const data = await forumApi.createComment(postId, content);
      return { postId, comment: data };
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Gửi bình luận thất bại');
    }
  }
);

// ── SLICE ─────────────────────────────────────────────────────────────────

const forumSlice = createSlice({
  name: 'forum',
  initialState: {
    posts: [],
    subforums: [],
    categories: [],
    comments: {},        // { [postId]: [...] }
    activeFilter: 'hot',
    loading: false,
    submitting: false,   // dùng khi tạo bài / subforum / comment
    commentsLoading: false,
    error: null,
  },
  reducers: {
    setFilter(state, action) {
      state.activeFilter = action.payload;
    },
    clearError(state) {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      // FETCH POSTS
      .addCase(fetchPosts.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchPosts.fulfilled, (state, action) => {
        state.loading = false;
        state.posts = action.payload;
      })
      .addCase(fetchPosts.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })

      // CREATE POST
      .addCase(createPost.pending, (state) => {
        state.submitting = true;
        state.error = null;
      })
      .addCase(createPost.fulfilled, (state, action) => {
        state.submitting = false;
        state.posts = [action.payload, ...state.posts];
      })
      .addCase(createPost.rejected, (state, action) => {
        state.submitting = false;
        state.error = action.payload;
      })

      // VOTE POST — cập nhật optimistic trong state
      .addCase(votePost.fulfilled, (state, action) => {
        const { id, voteType } = action.payload;
        const post = state.posts.find((p) => p.id === id);
        if (post) post.voted = voteType;
      })

      // FETCH CATEGORIES
      .addCase(fetchCategories.fulfilled, (state, action) => {
        state.categories = action.payload;
      })

      // FETCH SUBFORUMS
      .addCase(fetchSubforums.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchSubforums.fulfilled, (state, action) => {
        state.loading = false;
        state.subforums = action.payload;
      })
      .addCase(fetchSubforums.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })

      // CREATE SUBFORUM
      .addCase(createSubforum.pending, (state) => {
        state.submitting = true;
        state.error = null;
      })
      .addCase(createSubforum.fulfilled, (state, action) => {
        state.submitting = false;
        state.subforums = [...state.subforums, action.payload];
      })
      .addCase(createSubforum.rejected, (state, action) => {
        state.submitting = false;
        state.error = action.payload;
      })

      // FETCH COMMENTS
      .addCase(fetchComments.pending, (state) => {
        state.commentsLoading = true;
      })
      .addCase(fetchComments.fulfilled, (state, action) => {
        state.commentsLoading = false;
        state.comments[action.payload.postId] = action.payload.comments;
      })
      .addCase(fetchComments.rejected, (state, action) => {
        state.commentsLoading = false;
        state.error = action.payload;
      })

      // CREATE COMMENT
      .addCase(createComment.pending, (state) => {
        state.submitting = true;
      })
      .addCase(createComment.fulfilled, (state, action) => {
        state.submitting = false;
        const { postId, comment } = action.payload;
        if (!state.comments[postId]) state.comments[postId] = [];
        state.comments[postId].push(comment);
      })
      .addCase(createComment.rejected, (state, action) => {
        state.submitting = false;
        state.error = action.payload;
      });
  },
});

export const { setFilter, clearError } = forumSlice.actions;
export default forumSlice.reducer;
