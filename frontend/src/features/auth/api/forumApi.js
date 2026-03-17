import axiosInstance from '../../../services/axios';

export const forumApi = {
  // ── POSTS ──────────────────────────────────────────────────────────────
  getPosts: async (filter = 'hot') => {
    const response = await axiosInstance.get('/posts', { params: { filter } });
    return response.data;
  },

  getPostById: async (id) => {
    const response = await axiosInstance.get(`/posts/${id}`);
    return response.data;
  },

  createPost: async (postData) => {
    // postData: { title, content, community, type: 'text'|'image'|'link' }
    const response = await axiosInstance.post('/posts', postData);
    return response.data;
  },

  votePost: async (id, voteType) => {
    // voteType: 'up' | 'down' | null (bỏ vote)
    const response = await axiosInstance.put(`/posts/${id}/vote`, { voteType });
    return response.data;
  },

  deletePost: async (id) => {
    const response = await axiosInstance.delete(`/posts/${id}`);
    return response.data;
  },

  // ── SUBFORUMS ──────────────────────────────────────────────────────────
  getSubforums: async () => {
    const response = await axiosInstance.get('/subforums');
    return response.data;
  },

  // ── CATEGORIES ─────────────────────────────────────────────────────────
  getCategories: async () => {
    const response = await axiosInstance.get('/categories');
    return response.data;
  },

  createSubforum: async (subforumData) => {
    // subforumData: { name, description, detail }
    const response = await axiosInstance.post('/subforums', subforumData);
    return response.data;
  },

  // ── COMMENTS ───────────────────────────────────────────────────────────
  getComments: async (postId) => {
    const response = await axiosInstance.get(`/posts/${postId}/comments`);
    return response.data;
  },

  createComment: async (postId, content) => {
    const response = await axiosInstance.post(`/posts/${postId}/comments`, { content });
    return response.data;
  },

  voteComment: async (commentId, voteType) => {
    const response = await axiosInstance.put(`/comments/${commentId}/vote`, { voteType });
    return response.data;
  },
};
