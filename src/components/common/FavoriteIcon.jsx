import { IconButton, CircularProgress } from '@mui/material';
import { Star, StarBorder } from '@mui/icons-material';
import { useDispatch, useSelector } from 'react-redux';
import { toggleFavoriteAsync, selectIsFavorite, selectFavoritesLoading } from '../../store/slices/favoritesSlice';
import { useState } from 'react';

const FavoriteIcon = ({ listingId }) => {
  const dispatch = useDispatch();
  const isFavorite = useSelector((state) => selectIsFavorite(state, listingId));
  const globalLoading = useSelector(selectFavoritesLoading);
  const [localLoading, setLocalLoading] = useState(false);

  const handleToggle = async (e) => {
    e.stopPropagation(); // Prevent card click when clicking favorite button
    
    setLocalLoading(true);
    try {
      await dispatch(toggleFavoriteAsync(listingId)).unwrap();
    } catch (error) {
      console.error('Failed to toggle favorite:', error);
    } finally {
      setLocalLoading(false);
    }
  };

  const isLoading = localLoading || globalLoading;

  return (
    <IconButton
      onClick={handleToggle}
      size="small"
      disabled={isLoading}
      sx={{
        backgroundColor: 'transparent',
        '&:hover': {
          backgroundColor: 'rgba(0, 128, 128, 0.1)',
        }
      }}
      aria-label="add to favorites"
    >
      {isLoading ? (
        <CircularProgress size={20} sx={{ color: '#008080' }} />
      ) : isFavorite ? (
        <Star sx={{ color: '#008080' }} fontSize="small" />
      ) : (
        <StarBorder sx={{ color: '#008080' }} fontSize="small" />
      )}
    </IconButton>
  );
};

export default FavoriteIcon;

