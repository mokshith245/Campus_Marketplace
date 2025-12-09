import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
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
  InputAdornment
} from '@mui/material';
import {
  ArrowBack,
  CloudUpload,
  Delete,
  Category as CategoryIcon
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

const CreateListingPage = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [loading, setLoading] = useState(false);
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

  // Fetch categories on component mount
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const data = await categoryService.getAllCategories();
        setCategories(data);
      } catch (error) {
        console.error('Error fetching categories:', error);
        toast.error('Failed to load categories');
      }
    };
    fetchCategories();
  }, []);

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
    if (images.length + files.length > 5) {
      toast.error('Maximum 5 images allowed');
      e.target.value = ''; // Reset input
      return;
    }

    const validFiles = [];
    const invalidFiles = [];

    files.forEach(file => {
      if (file.size > 5 * 1024 * 1024) { // 5MB limit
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
      e.target.value = ''; // Reset input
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

    e.target.value = ''; // Reset input for next selection
  };

  const handleRemoveImage = (index) => {
    setImages(prev => prev.filter((_, i) => i !== index));
    setImagePreviews(prev => prev.filter((_, i) => i !== index));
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
    } else if (isNaN(formData.price) || parseFloat(formData.price) <= 0) {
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

    setLoading(true);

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

      const newListing = await listingService.createListing(listingData);
      
      console.log('New listing created:', newListing);
      
      // Upload images if any
      if (images.length > 0) {
        try {
          await listingService.uploadListingImages(newListing.id, images);
          toast.success('Listing created with images successfully!');
        } catch (imageError) {
          console.error('Error uploading images:', imageError);
          toast.warning('Listing created but some images failed to upload');
        }
      } else {
        toast.success('Listing created successfully!');
      }
      
      navigate('/my-listings');
    } catch (error) {
      console.error('Error creating listing:', error);
      toast.error('Failed to create listing. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#f5f7f9' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: { xs: 3, md: 6 } }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', gap: 2, flexWrap: 'wrap' }}>
          <Button
            startIcon={<ArrowBack />}
            onClick={() => navigate(-1)}
            sx={{ color: '#008080' }}
          >
            Back
          </Button>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, flexGrow: 1 }}>
            <CategoryIcon sx={{ fontSize: 36, color: '#008080' }} />
            <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
              Create New Listing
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

              {/* Category */}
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
                  Upload up to 5 images. Maximum file size: 5MB each.
                </Typography>
                
                <Box
                  sx={{
                    border: '2px dashed #ccc',
                    borderRadius: 2,
                    p: { xs: 2, md: 4 },
                    textAlign: 'center',
                    backgroundColor: '#f9f9f9',
                    cursor: 'pointer',
                    '&:hover': {
                      borderColor: '#008080',
                      backgroundColor: '#f0f8f8'
                    }
                  }}
                  onClick={() => document.getElementById('image-upload').click()}
                >
                  <input
                    id="image-upload"
                    type="file"
                    accept="image/*"
                    multiple
                    onChange={handleImageChange}
                    style={{ display: 'none' }}
                    disabled={images.length >= 5}
                  />
                  <CloudUpload sx={{ fontSize: 48, color: '#008080', mb: 1 }} />
                  <Typography variant="body1" sx={{ mb: 1 }}>
                    Click to upload images
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    PNG, JPG, JPEG up to 5MB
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
                    onClick={() => navigate(-1)}
                    disabled={loading}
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
                    disabled={loading}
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
                    {loading ? (
                      <>
                        <CircularProgress size={20} sx={{ mr: 1, color: 'white' }} />
                        Creating...
                      </>
                    ) : (
                      'Create Listing'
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
            <strong>Note:</strong> Your listing will be saved and visible in "My Listings". In production, listings will be stored on the server.
          </Typography>
        </Alert>
      </Container>
    </Box>
  );
};

export default CreateListingPage;
