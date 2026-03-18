import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import {
  fetchPosts,
  createPost,
  votePost,
  fetchSubforums,
  createSubforum,
  fetchCategories,
  setFilter,
} from '../stores/forumSlice';
import { logoutUser } from '../../auth/store/authSlice';
import { mapSubforum, mapCategory } from '../../../utils/forumMappers';
import { POSTS, COMMUNITIES, CATEGORIES } from '../constants/mockData';

export const useForum = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { posts: reduxPosts, subforums, categories: reduxCategories, activeFilter, loading, submitting } =
    useSelector((state) => state.forum);
  const { user } = useSelector((state) => state.auth);

  // Fallback về mock data nếu API chưa sẵn sàng
  const posts = reduxPosts.length > 0 ? reduxPosts : POSTS;
  const communities = subforums.length > 0 ? subforums.map(mapSubforum) : COMMUNITIES;
  const displayCategories = reduxCategories.length > 0 ? reduxCategories.map(mapCategory) : CATEGORIES;

  useEffect(() => {
    dispatch(fetchPosts(activeFilter));
    dispatch(fetchSubforums());
    dispatch(fetchCategories());
  }, [dispatch, activeFilter]);

  const handleFilterChange = (key) => {
    dispatch(setFilter(key));
  };

  const handleCreatePost = async (postData, onSuccess) => {
    try {
      await dispatch(createPost({ ...postData, authorId: user?.id })).unwrap();
      onSuccess?.();
    } catch {
      // lỗi đã được lưu vào state.forum.error
    }
  };

  const handleCreateSubforum = async (subData, onSuccess) => {
    try {
      await dispatch(createSubforum(subData)).unwrap();
      onSuccess?.(`f/${subData.name}`);
    } catch {
      // lỗi đã được lưu vào state.forum.error
    }
  };

  const handleVote = (id, voteType) => {
    dispatch(votePost({ id, voteType }));
  };

  const handleLogout = () => {
    dispatch(logoutUser()).finally(() => navigate('/login'));
  };

  return {
    posts,
    communities,
    displayCategories,
    activeFilter,
    loading,
    submitting,
    user,
    handleFilterChange,
    handleCreatePost,
    handleCreateSubforum,
    handleVote,
    handleLogout,
  };
};