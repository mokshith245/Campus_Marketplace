import { IconButton } from '@mui/material';
import { ShoppingCart, ShoppingCartOutlined } from '@mui/icons-material';
import { useDispatch, useSelector } from 'react-redux';
import { addToCart, removeFromCart, selectIsInCart } from '../../store/slices/cartSlice';

const CartIcon = ({ listing, showBadge = false }) => {
  const dispatch = useDispatch();
  const isInCart = useSelector((state) => selectIsInCart(state, listing?.id));

  const handleToggle = (e) => {
    e.stopPropagation(); // Prevent card click when clicking cart button
    
    // Check if item is sold
    if (listing?.status === 'SOLD') {
      alert('This item has been sold and cannot be added to cart');
      return;
    }
    
    if (isInCart) {
      dispatch(removeFromCart(listing.id));
      alert('Removed from cart');
    } else {
      dispatch(addToCart(listing));
      alert('Added to cart');
    }
  };

  // Hide cart icon if item is sold
  if (listing?.status === 'SOLD') {
    return null;
  }

  if (showBadge) {
    return (
      <IconButton
        onClick={handleToggle}
        size="small"
        sx={{
          color: isInCart ? '#008080' : 'inherit',
          backgroundColor: 'transparent',
          '&:hover': {
            backgroundColor: 'rgba(0, 128, 128, 0.1)',
          }
        }}
        aria-label={isInCart ? 'remove from cart' : 'add to cart'}
      >
        {isInCart ? <ShoppingCart fontSize="small" /> : <ShoppingCartOutlined fontSize="small" />}
      </IconButton>
    );
  }

  return (
    <IconButton
      onClick={handleToggle}
      sx={{
        position: 'absolute',
        top: 8,
        left: 8,
        zIndex: 10,
        backgroundColor: 'rgba(255, 255, 255, 0.9)',
        '&:hover': {
          backgroundColor: 'rgba(255, 255, 255, 1)',
        },
        color: isInCart ? '#008080' : 'inherit',
      }}
      aria-label={isInCart ? 'remove from cart' : 'add to cart'}
    >
      {isInCart ? <ShoppingCart /> : <ShoppingCartOutlined />}
    </IconButton>
  );
};

export default CartIcon;

