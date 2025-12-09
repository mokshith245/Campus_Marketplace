import { useState } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
  Button,
  TextField,
  MenuItem,
  Box,
  Typography
} from '@mui/material';
import { Report } from '@mui/icons-material';
import { toast } from 'react-toastify';
import { reportListing } from '../../services/reportService';

const reportReasons = [
  { value: 'INAPPROPRIATE_CONTENT', label: 'Inappropriate content' },
  { value: 'FAKE_LISTING', label: 'Fake listing' },
  { value: 'SPAM', label: 'Spam' },
  { value: 'FRAUD', label: 'Fraud or scam' },
  { value: 'HARASSMENT', label: 'Harassment or offensive content' },
  { value: 'PROHIBITED_ITEM', label: 'Prohibited item' },
  { value: 'OTHER', label: 'Other' }
];

const ReportListingDialog = ({ open, onClose, listingId, listingTitle }) => {
  const [reason, setReason] = useState('');
  const [description, setDescription] = useState('');
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});

  const handleSubmit = async () => {
    const newErrors = {};

    if (!reason) {
      newErrors.reason = 'Please select a reason';
    }

    if (!description.trim()) {
      newErrors.description = 'Please provide a description';
    } else if (description.trim().length < 10) {
      newErrors.description = 'Description must be at least 10 characters';
    }

    setErrors(newErrors);

    if (Object.keys(newErrors).length > 0) {
      return;
    }

    setLoading(true);

    try {
      // Submit report to backend
      await reportListing(listingId, reason, description.trim());

      toast.success('Report submitted successfully. Admin will review it.');
      
      // Reset form
      setReason('');
      setDescription('');
      setErrors({});
      onClose();
    } catch (error) {
      console.error('Error submitting report:', error);
      toast.error(error.response?.data?.message || 'Failed to submit report. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleClose = () => {
    setReason('');
    setDescription('');
    setErrors({});
    onClose();
  };

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="sm" fullWidth>
      <DialogTitle>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <Report sx={{ color: '#ff9800' }} />
          <Typography variant="h6">Report Listing</Typography>
        </Box>
      </DialogTitle>
      <DialogContent>
        <DialogContentText sx={{ mb: 2 }}>
          Report <strong>{listingTitle}</strong> for review by administrators.
        </DialogContentText>

        <TextField
          fullWidth
          select
          label="Reason"
          value={reason}
          onChange={(e) => {
            setReason(e.target.value);
            if (errors.reason) {
              setErrors({ ...errors, reason: '' });
            }
          }}
          error={!!errors.reason}
          helperText={errors.reason}
          sx={{ mb: 2, mt: 1 }}
          required
        >
          {reportReasons.map((option) => (
            <MenuItem key={option.value} value={option.value}>
              {option.label}
            </MenuItem>
          ))}
        </TextField>

        <TextField
          fullWidth
          multiline
          rows={4}
          label="Description"
          value={description}
          onChange={(e) => {
            setDescription(e.target.value);
            if (errors.description) {
              setErrors({ ...errors, description: '' });
            }
          }}
          error={!!errors.description}
          helperText={errors.description || 'Please provide details about why you are reporting this listing'}
          required
          placeholder="Explain why you are reporting this listing..."
        />
      </DialogContent>
      <DialogActions>
        <Button onClick={handleClose} sx={{ color: '#008080' }}>
          Cancel
        </Button>
        <Button
          onClick={handleSubmit}
          variant="contained"
          disabled={loading}
          sx={{
            backgroundColor: '#ff9800',
            '&:hover': {
              backgroundColor: '#f57c00'
            }
          }}
        >
          {loading ? 'Submitting...' : 'Submit Report'}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default ReportListingDialog;
