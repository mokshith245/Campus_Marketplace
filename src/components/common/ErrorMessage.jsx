import { Alert } from '@mui/material';

const ErrorMessage = ({ message, severity = 'error' }) => {
  if (!message) return null;

  return (
    <Alert severity={severity} sx={{ mt: 2, mb: 2 }}>
      {message}
    </Alert>
  );
};

export default ErrorMessage;

