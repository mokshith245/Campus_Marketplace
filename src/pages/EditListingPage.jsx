import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  MenuItem,
  Grid,
  Alert,
  CircularProgress,
  IconButton,
  InputAdornment,
  Chip
} from '@mui/material';
import {
  ArrowBack,
  CloudUpload,
  Delete,
  Edit as EditIcon
} from '@mui/icons-material';
import Navbar from '../components/common/Navbar';
import { useAuth } from '../hooks/useAuth';
import { toast } from 'react-toastify';
import * as listingService from '../services/listingService';
import * as categoryService from '../services/categoryService';

const conditions = ['New', 'Like New', 'Excellent', 'Good', 'Fair'];

// Condition mapping to backend enum
const conditionMapping = {
  'New': 'NEW',
  'Like New': 'LIKE_NEW',
  'Excellent': 'GOOD',
  'Good': 'GOOD',
  'Fair': 'FAIR'
};

// Reverse mapping for display
const reverseConditionMapping = {
  'NEW': 'New',
  'LIKE_NEW': 'Like New',
  'GOOD': 'Good',
  'FAIR': 'Fair'
};

const EditListingPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [errors, setErrors] = useState({});
  const [categories, setCategories] = useState([]);
  
  // Form state
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    categoryId: '',
    price: '',
    condition: '',
    location: '',
    isNegotiable: true
  });
  
  const [images, setImages] = useState([]);
  const [imagePreviews, setImagePreviews] = useState([]);
  const [existingImages, setExistingImages] = useState([]);

  // Fetch categories and listing data
  useEffect(() => {
    const fetchData = async () => {
      try {
        // Fetch categories
        const categoriesData = await categoryService.getAllCategories();
        setCategories(categoriesData);

        // Fetch listing details
        const listingData = await listingService.getListingById(parseInt(id));
        
        // Security check: verify user is the seller
        const currentUserId = user?.userId || parseInt(localStorage.getItem('userId'));
        if (listingData.sellerId !== currentUserId) {
          toast.error('You can only edit your own listings');
          navigate('/my-listings');
          return;
        }

        // Populate form with existing data
        setFormData({
          title: listingData.title || '',
          description: listingData.description || '',
          categoryId: listingData.categoryId || '',
          price: listingData.price?.toString() || '',
          condition: reverseConditionMapping[listingData.condition] || '',
          location: listingData.location || '',
          isNegotiable: listingData.isNegotiable !== undefined ? listingData.isNegotiable : true
        });

        // Set existing images
        if (listingData.images && listingData.images.length > 0) {
          setExistingImages(listingData.images);
          setImagePreviews(listingData.images);
        } else if (listingData.primaryImage) {
          setExistingImages([listingData.primaryImage]);
          setImagePreviews([listingData.primaryImage]);
        }

        setLoading(false);
      } catch (error) {
        console.error('Error fetching data:', error);
        toast.error('Failed to load listing details');
        navigate('/my-listings');
      }
    };

    fetchData();
  }, [id, user, navigate]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const handleImageChange = (e) => {
    const files = Array.from(e.target.files);
    const totalImages = existingImages.length + images.length + files.length;
    
    if (totalImages > 5) {
      toast.error('Maximum 5 images allowed');
      e.target.value = '';
      return;
    }

    const validFiles = [];
    const invalidFiles = [];

    files.forEach(file => {
      if (file.size > 5 * 1024 * 1024) {
        invalidFiles.push({ name: file.name, reason: 'too large' });
        return;
      }
      if (!file.type.startsWith('image/')) {
        invalidFiles.push({ name: file.name, reason: 'not an image' });
        return;
      }
      validFiles.push(file);
    });

    if (invalidFiles.length > 0) {
      invalidFiles.forEach(({ name, reason }) => {
        toast.error(`${name} ${reason === 'too large' ? 'is too large (max 5MB)' : 'is not an image file'}`);
      });
    }

    if (validFiles.length === 0) {
      e.target.value = '';
      return;
    }

    // Process valid files
    let completed = 0;
    const newPreviews = [];
    const newImages = [...validFiles];

    validFiles.forEach((file, index) => {
      const reader = new FileReader();
      reader.onloadend = () => {
        newPreviews[index] = reader.result;
        completed++;
        
        if (completed === validFiles.length) {
          setImagePreviews(prev => [...prev, ...newPreviews]);
          setImages(prev => [...prev, ...newImages]);
        }
      };
      reader.readAsDataURL(file);
    });

    e.target.value = '';
  };

  const handleRemoveImage = (index) => {
    if (index < existingImages.length) {
      // Remove from existing images
      setExistingImages(prev => prev.filter((_, i) => i !== index));
      setImagePreviews(prev => prev.filter((_, i) => i !== index));
    } else {
      // Remove from new images
      const newImageIndex = index - existingImages.length;
      setImages(prev => prev.filter((_, i) => i !== newImageIndex));
      setImagePreviews(prev => prev.filter((_, i) => i !== index));
    }
  };

  const validateForm = () => {
    const newErrors = {};

    if (!formData.title.trim()) {
      newErrors.title = 'Title is required';
    } else if (formData.title.trim().length < 3) {
      newErrors.title = 'Title must be at least 3 characters';
    }

    if (!formData.description.trim()) {
      newErrors.description = 'Description is required';
    } else if (formData.description.trim().length < 10) {
      newErrors.description = 'Description must be at least 10 characters';
    }

    if (!formData.categoryId) {
      newErrors.categoryId = 'Category is required';
    }

    if (!formData.price) {
      newErrors.price = 'Price is required';
    } else if (isNaN(formData.price) || parseFloat(formData.price) < 0) {
      newErrors.price = 'Price must be a positive number';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) {
      toast.error('Please fix the errors in the form');
      return;
    }

    setSaving(true);

    try {
      const listingData = {
        title: formData.title.trim(),
        description: formData.description.trim(),
        categoryId: parseInt(formData.categoryId),
        price: parseFloat(formData.price),
        condition: formData.condition ? conditionMapping[formData.condition] : 'GOOD',
        location: formData.location.trim() || null,
        isNegotiable: formData.isNegotiable,
        tags: []
      };

      await listingService.updateListing(parseInt(id), listingData);
      
      // Upload new images if any
      if (images.length > 0) {
        try {
          await listingService.uploadListingImages(parseInt(id), images);
          toast.success('Listing updated with new images successfully!');
        } catch (imageError) {
          console.error('Error uploading images:', imageError);
          toast.warning('Listing updated but some images failed to upload');
        }
      } else {
        toast.success('Listing updated successfully!');
      }
      
      navigate('/my-listings');
    } catch (error) {
      console.error('Error updating listing:', error);
      toast.error('Failed to update listing. Please try again.');
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#f5f7f9' }}>
        <Navbar />
        <Container maxWidth="lg" sx={{ py: 6, display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '60vh' }}>
          <CircularProgress sx={{ color: '#008080' }} />
        </Container>
      </Box>
    );
  }

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f5f7f9' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: { xs: 3, md: 6 } }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', gap: 2, flexWrap: 'wrap' }}>
          <Button
            startIcon={<ArrowBack />}
            onClick={() => navigate('/my-listings')}
            sx={{ color: '#008080' }}
          >
            Back
          </Button>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, flexGrow: 1 }}>
            <EditIcon sx={{ fontSize: 36, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              Edit Listing
            </Typography>
          </Box>
        </Box>

        <Paper
          elevation={6}
          sx={{
            p: { xs: 3, md: 4 },
            borderRadius: 3,
            maxWidth: 1100,
            mx: 'auto',
            backgroundColor: '#ffffff'
          }}
        >
          <form onSubmit={handleSubmit}>
            <Grid container spacing={3}>
              {/* Title */}
              <Grid item xs={12} md={6}>
                <TextField
                  fullWidth
                  label="Title"
                  name="title"
                  value={formData.title}
                  onChange={handleChange}
                  error={!!errors.title}
                  helperText={errors.title || ' '}
                  FormHelperTextProps={{ sx: { minHeight: 24 } }}
                  required
                  placeholder="e.g., Calculus Textbook - CMPE 202"
                />
              </Grid>

              <Grid item xs={12} md={3}>
                <TextField
                  fullWidth
                  label="Price ($)"
                  name="price"
                  type="number"
                  value={formData.price}
                  onChange={handleChange}
                  error={!!errors.price}
                  helperText={errors.price || 'Enter the selling price'}
                  FormHelperTextProps={{ sx: { minHeight: 24 } }}
                  required
                  inputProps={{ min: 0, step: 0.01 }}
                  InputProps={{
                    startAdornment: <InputAdornment position="start">$</InputAdornment>
                  }}
                />
              </Grid>

              <Grid item xs={12} md={3}>
                <TextField
                  fullWidth
                  select
                  label="Category"
                  name="categoryId"
                  value={formData.categoryId}
                  onChange={handleChange}
                  error={!!errors.categoryId}
                  helperText={errors.categoryId || 'Select the most relevant category'}
                  FormHelperTextProps={{ sx: { minHeight: 24 } }}
                  required
                  InputLabelProps={{ shrink: true }}
                  SelectProps={{
                    displayEmpty: true,
                    renderValue: (value) => {
                      if (!value) {
                        return <Typography color="text.secondary">Select a category</Typography>;
                      }
                      const match = categories.find(cat => String(cat.id) === String(value));
                      return match ? match.name : value;
                    }
                  }}
                >
                  <MenuItem value="" disabled>
                    <Typography color="text.secondary">Select a category</Typography>
                  </MenuItem>
                  {categories.map((category) => (
                    <MenuItem key={category.id} value={category.id}>
                      {category.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>

              {/* Description */}
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Description"
                  name="description"
                  value={formData.description}
                  onChange={handleChange}
                  error={!!errors.description}
                  helperText={errors.description || 'Provide helpful details buyers should know'}
                  FormHelperTextProps={{ sx: { minHeight: 24 } }}
                  required
                  multiline
                  rows={4}
                  placeholder="Describe your item in detail..."
                />
              </Grid>

              {/* Condition and Location */}
              <Grid item xs={12} md={6}>
                <TextField
                  fullWidth
                  select
                  label="Item Condition"
                  name="condition"
                  value={formData.condition}
                  onChange={handleChange}
                  helperText="Optional - How good is the item's condition?"
                  FormHelperTextProps={{ sx: { minHeight: 24 } }}
                  InputLabelProps={{ shrink: true }}
                  SelectProps={{
                    displayEmpty: true,
                    renderValue: (value) => {
                      if (!value) {
                        return <Typography color="text.secondary">Select condition</Typography>;
                      }
                      return value;
                    }
                  }}
                >
                  <MenuItem value="" disabled>
                    <Typography color="text.secondary">Select condition</Typography>
                  </MenuItem>
                  {conditions.map((condition) => (
                    <MenuItem key={condition} value={condition}>
                      {condition}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>

              <Grid item xs={12} md={6}>
                <TextField
                  fullWidth
                  label="Location"
                  name="location"
                  value={formData.location}
                  onChange={handleChange}
                  helperText="Optional (e.g., Campus Library Area)"
                  FormHelperTextProps={{ sx: { minHeight: 24 } }}
                  placeholder="Where can buyers pick up?"
                />
              </Grid>

              {/* Image Upload */}
              <Grid item xs={12}>
                <Typography variant="subtitle1" gutterBottom sx={{ fontWeight: 'bold', mb: 1 }}>
                  Images (Optional)
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                  Upload up to 5 images total. Maximum file size: 5MB each.
                </Typography>
                
                <Box
                  sx={{
                    border: '2px dashed #ccc',
                    borderRadius: 2,
                    p: { xs: 2, md: 4 },
                    textAlign: 'center',
                    backgroundColor: '#f9f9f9',
                    cursor: imagePreviews.length >= 5 ? 'not-allowed' : 'pointer',
                    opacity: imagePreviews.length >= 5 ? 0.5 : 1,
                    '&:hover': {
                      borderColor: imagePreviews.length >= 5 ? '#ccc' : '#008080',
                      backgroundColor: imagePreviews.length >= 5 ? '#f9f9f9' : '#f0f8f8'
                    }
                  }}
                  onClick={() => {
                    if (imagePreviews.length < 5) {
                      document.getElementById('image-upload').click();
                    }
                  }}
                >
                  <input
                    id="image-upload"
                    type="file"
                    accept="image/*"
                    multiple
                    onChange={handleImageChange}
                    style={{ display: 'none' }}
                    disabled={imagePreviews.length >= 5}
                  />
                  <CloudUpload sx={{ fontSize: 48, color: '#008080', mb: 1 }} />
                  <Typography variant="body1" sx={{ mb: 1 }}>
                    {imagePreviews.length >= 5 ? 'Maximum images reached' : 'Click to upload more images'}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    PNG, JPG, JPEG up to 5MB ({imagePreviews.length}/5)
                  </Typography>
                </Box>

                {/* Image Previews */}
                {imagePreviews.length > 0 && (
                  <Box sx={{ mt: 2, display: 'flex', flexWrap: 'wrap', gap: 2 }}>
                    {imagePreviews.map((preview, index) => (
                      <Box
                        key={index}
                        sx={{
                          position: 'relative',
                          width: 150,
                          height: 150,
                          borderRadius: 2,
                          overflow: 'hidden',
                          border: '1px solid #e0e0e0'
                        }}
                      >
                        <img
                          src={preview}
                          alt={`Preview ${index + 1}`}
                          style={{
                            width: '100%',
                            height: '100%',
                            objectFit: 'cover'
                          }}
                        />
                        <IconButton
                          size="small"
                          onClick={() => handleRemoveImage(index)}
                          sx={{
                            position: 'absolute',
                            top: 4,
                            right: 4,
                            backgroundColor: 'rgba(255, 255, 255, 0.9)',
                            '&:hover': {
                              backgroundColor: 'rgba(255, 255, 255, 1)'
                            }
                          }}
                        >
                          <Delete fontSize="small" />
                        </IconButton>
                        {index < existingImages.length && (
                          <Chip
                            label="Existing"
                            size="small"
                            sx={{
                              position: 'absolute',
                              bottom: 4,
                              left: 4,
                              fontSize: '0.65rem'
                            }}
                          />
                        )}
                      </Box>
                    ))}
                  </Box>
                )}
              </Grid>

              {/* Submit Buttons */}
              <Grid item xs={12}>
                <Box sx={{ display: 'flex', gap: 2, justifyContent: 'flex-end', mt: 2 }}>
                  <Button
                    variant="outlined"
                    onClick={() => navigate('/my-listings')}
                    disabled={saving}
                    sx={{
                      borderColor: '#008080',
                      color: '#008080',
                      '&:hover': {
                        borderColor: '#006666',
                        backgroundColor: 'rgba(0, 128, 128, 0.1)'
                      }
                    }}
                  >
                    Cancel
                  </Button>
                  <Button
                    type="submit"
                    variant="contained"
                    disabled={saving}
                    sx={{
                      backgroundColor: '#008080',
                      '&:hover': {
                        backgroundColor: '#006666'
                      },
                      '&:disabled': {
                        backgroundColor: '#ccc'
                      },
                      minWidth: 120
                    }}
                  >
                    {saving ? (
                      <>
                        <CircularProgress size={20} sx={{ mr: 1, color: 'white' }} />
                        Saving...
                      </>
                    ) : (
                      'Save Changes'
                    )}
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </form>
        </Paper>

        {/* Info Alert */}
        <Alert severity="info" sx={{ mt: 3 }}>
          <Typography variant="body2">
            <strong>Note:</strong> Changes will be immediately visible to buyers. Only you can edit your listings.
          </Typography>
        </Alert>
      </Container>
    </Box>
  );
};

export default EditListingPage;
