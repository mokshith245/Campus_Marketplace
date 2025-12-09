import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Container,
  Paper,
  Typography,
  Tabs,
  Tab,
  Grid,
  Card,
  CardContent,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Chip,
  Button,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
  Alert,
  CircularProgress,
  Badge,
  TextField
} from '@mui/material';
import {
  AdminPanelSettings,
  Report,
  People,
  BarChart,
  CheckCircle,
  Delete,
  Block,
  Check,
  PendingActions,
  Close
} from '@mui/icons-material';
import {
  LineChart,
  Line,
  BarChart as RechartsBarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer
} from 'recharts';
import Navbar from '../components/common/Navbar';
import { useAuth } from '../hooks/useAuth';
import { toast } from 'react-toastify';
import { getPendingListings, approveListing, denyListing, getAdminStatistics } from '../services/adminService';
import { getAllReports, getPendingReports, resolveReport, rejectReport, takeActionOnReport } from '../services/reportService';

const mockUsers = [
  {
    id: 1,
    email: 'john.doe@university.edu',
    firstName: 'John',
    lastName: 'Doe',
    role: 'SELLER',
    status: 'ACTIVE',
    listingsCount: 3,
    joinedAt: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000)
  },
  {
    id: 2,
    email: 'jane.smith@university.edu',
    firstName: 'Jane',
    lastName: 'Smith',
    role: 'BUYER',
    status: 'ACTIVE',
    listingsCount: 0,
    joinedAt: new Date(Date.now() - 20 * 24 * 60 * 60 * 1000)
  },
  {
    id: 3,
    email: 'bob.johnson@university.edu',
    firstName: 'Bob',
    lastName: 'Johnson',
    role: 'SELLER',
    status: 'SUSPENDED',
    listingsCount: 5,
    joinedAt: new Date(Date.now() - 45 * 24 * 60 * 60 * 1000)
  },
  {
    id: 4,
    email: 'alice.williams@university.edu',
    firstName: 'Alice',
    lastName: 'Williams',
    role: 'BUYER',
    status: 'ACTIVE',
    listingsCount: 1,
    joinedAt: new Date(Date.now() - 15 * 24 * 60 * 60 * 1000)
  }
];

const AdminPanelPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState(0);
  const [reports, setReports] = useState([]);
  const [users, setUsers] = useState([]);
  const [pendingListings, setPendingListings] = useState([]);
  const [statistics, setStatistics] = useState({
    totalUsers: 0,
    activeUsers: 0,
    totalListings: 0,
    activeListings: 0,
    pendingReports: 0,
    totalReports: 0,
    pendingListings: 0,
    soldListings: 0
  });
  const [loading, setLoading] = useState(true);
  const [resolveDialogOpen, setResolveDialogOpen] = useState(false);
  const [selectedReport, setSelectedReport] = useState(null);
  const [suspendDialogOpen, setSuspendDialogOpen] = useState(false);
  const [selectedUser, setSelectedUser] = useState(null);
  const [deleteListingDialogOpen, setDeleteListingDialogOpen] = useState(false);
  const [selectedListing, setSelectedListing] = useState(null);
  const [approveDialogOpen, setApproveDialogOpen] = useState(false);
  const [denyDialogOpen, setDenyDialogOpen] = useState(false);
  const [listingToApprove, setListingToApprove] = useState(null);
  const [listingToDeny, setListingToDeny] = useState(null);
  const [viewListingDialogOpen, setViewListingDialogOpen] = useState(false);
  const [viewReportDialogOpen, setViewReportDialogOpen] = useState(false);
  const [selectedListingForView, setSelectedListingForView] = useState(null);
  const [selectedReportForView, setSelectedReportForView] = useState(null);

  useEffect(() => {
    // Check if user is admin or super admin
    if (user?.role !== 'ADMIN' && user?.role !== 'SUPER_ADMIN') {
      toast.error('Access denied. Admin only.');
      return;
    }
    loadData();
  }, [user]);

  const loadData = async () => {
    setLoading(true);
    try {
      console.log('Loading admin panel data...');
      
      // Fetch real data from APIs
      const [reportsResponse, pendingResponse, statsResponse] = await Promise.all([
        getPendingReports(),
        getPendingListings(),
        getAdminStatistics()
      ]);
      
      console.log('Reports:', reportsResponse);
      console.log('Pending listings:', pendingResponse);
      console.log('Stats:', statsResponse);
      
      const reportsData = reportsResponse || [];
      const pending = pendingResponse;
      
      // Get real statistics from API
      const { totalUsers, totalListings } = statsResponse;
      
      // Calculate other statistics
      const soldListings = Math.max(0, totalListings - 60 - pending.length);
      
      setReports(reportsData);
      setUsers(mockUsers); // Keep mock users for now
      setPendingListings(pending);
      setStatistics({
        totalUsers: totalUsers,
        activeUsers: Math.floor(totalUsers * 0.95), // Estimate 95% are active
        totalListings: totalListings,
        activeListings: 60, // TODO: Get from backend when endpoint available
        pendingReports: reportsData.length,
        totalReports: reportsData.length,
        pendingListings: pending.length,
        soldListings: soldListings
      });
      
      console.log('Statistics set to:', {
        totalUsers,
        totalListings,
        pendingReports: reportsData.length,
        pendingListings: pending.length
      });
    } catch (error) {
      console.error('Error loading admin data:', error);
      toast.error('Failed to load admin data: ' + (error.response?.data?.message || error.message));
      // Set default values on error
      setReports([]);
      setUsers(mockUsers);
      setPendingListings([]);
      setStatistics({
        totalUsers: 0,
        activeUsers: 0,
        totalListings: 0,
        activeListings: 0,
        pendingReports: 0,
        totalReports: 0,
        pendingListings: 0,
        soldListings: 0
      });
    } finally {
      setLoading(false);
    }
  };

  const handleResolveReport = async (reportId, action) => {
    try {
      // Take action on the report (REMOVE_LISTING, WARN_USER, SUSPEND_USER)
      const actionType = action === 'delete' ? 'REMOVE_LISTING' : 'WARN_USER';
      await resolveReport(reportId, actionType, 'Report resolved by admin');
      
      // Remove resolved report from local state immediately
      setReports(prev => prev.filter(r => r.id !== reportId));
      setStatistics(prev => ({
        ...prev,
        pendingReports: Math.max(0, prev.pendingReports - 1)
      }));
      
      toast.success(`Report ${action === 'delete' ? 'resolved and listing deleted' : 'resolved'}`);
      setResolveDialogOpen(false);
      setSelectedReport(null);
      
      // Reload data to reflect changes
      loadData();
    } catch (error) {
      console.error('Error resolving report:', error);
      toast.error('Failed to resolve report');
    }
  };

  const handleRejectReport = async (reportId) => {
    try {
      await rejectReport(reportId, 'Report rejected as invalid');
      
      // Remove rejected report from local state immediately
      setReports(prev => prev.filter(r => r.id !== reportId));
      setStatistics(prev => ({
        ...prev,
        pendingReports: Math.max(0, prev.pendingReports - 1)
      }));
      
      toast.success('Report rejected successfully');
      setResolveDialogOpen(false);
      setSelectedReport(null);
    } catch (error) {
      console.error('Error rejecting report:', error);
      toast.error('Failed to reject report');
    }
  };

  const handleSuspendUser = async (userId, suspend) => {
    try {
      // TODO: Replace with actual API call
      // await api.put(`/admin/users/${userId}/suspend`, { suspend });
      
      // Mock update
      setUsers(prev => prev.map(u => 
        u.id === userId ? { ...u, status: suspend ? 'SUSPENDED' : 'ACTIVE' } : u
      ));
      
      toast.success(`User ${suspend ? 'suspended' : 'activated'} successfully`);
      setSuspendDialogOpen(false);
      setSelectedUser(null);
    } catch (error) {
      console.error('Error suspending user:', error);
      toast.error('Failed to update user status');
    }
  };

  const handleDeleteListing = async (reportId) => {
    try {
      // Resolve the report with REMOVE_LISTING action to delete the listing
      await resolveReport(
        reportId, 
        'REMOVE_LISTING',
        'Listing removed by admin via quick delete action'
      );
      
      // Remove the resolved report from the UI
      setReports(prev => prev.filter(r => r.id !== reportId));
      
      toast.success('Report resolved and listing deleted successfully');
      setDeleteListingDialogOpen(false);
      setSelectedReport(null);
    } catch (error) {
      console.error('Error deleting listing:', error);
      toast.error('Failed to delete listing');
    }
  };

  const handleApproveListing = async (listingId) => {
    try {
      await approveListing(listingId);
      setPendingListings(prev => prev.filter(l => l.id !== listingId));
      setStatistics(prev => ({
        ...prev,
        pendingListings: prev.pendingListings - 1,
        totalListings: prev.totalListings + 1,
        activeListings: prev.activeListings + 1
      }));
      toast.success('Listing approved successfully');
      setApproveDialogOpen(false);
      setListingToApprove(null);
    } catch (error) {
      console.error('Error approving listing:', error);
      toast.error('Failed to approve listing');
    }
  };

  const handleDenyListing = async (listingId, reason = '') => {
    try {
      await denyListing(listingId, reason);
      setPendingListings(prev => prev.filter(l => l.id !== listingId));
      setStatistics(prev => ({
        ...prev,
        pendingListings: prev.pendingListings - 1
      }));
      toast.success('Listing denied successfully');
      setDenyDialogOpen(false);
      setListingToDeny(null);
    } catch (error) {
      console.error('Error denying listing:', error);
      toast.error('Failed to deny listing');
    }
  };

  const formatDate = (date) => {
    return new Date(date).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  if (user?.role !== 'ADMIN' && user?.role !== 'SUPER_ADMIN') {
    return (
      <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
        <Navbar />
        <Container maxWidth="md" sx={{ py: 4 }}>
          <Alert severity="error">
            Access denied. This page is only available to administrators.
          </Alert>
        </Container>
      </Box>
    );
  }

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: '#ffffff' }}>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {/* Header */}
        <Box sx={{ mb: 4, display: 'flex', alignItems: 'center', gap: 2 }}>
          <AdminPanelSettings sx={{ fontSize: 40, color: '#008080' }} />
          <Typography variant="h4" sx={{ color: '#008080', fontWeight: 'bold' }}>
            Admin Panel
          </Typography>
        </Box>

        {/* Statistics Cards */}
        <Grid container spacing={3} sx={{ mb: 4 }}>
          <Grid item xs={12} sm={6} md={4}>
            <Card sx={{ backgroundColor: '#008080', color: 'white' }}>
              <CardContent>
                <Typography variant="h3" sx={{ fontWeight: 'bold', mb: 1 }}>
                  {statistics.totalUsers}
                </Typography>
                <Typography variant="body2">Total Users</Typography>
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <Card sx={{ backgroundColor: '#006666', color: 'white' }}>
              <CardContent>
                <Typography variant="h3" sx={{ fontWeight: 'bold', mb: 1 }}>
                  {statistics.totalListings}
                </Typography>
                <Typography variant="body2">Total Listings</Typography>
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <Card sx={{ backgroundColor: '#ff9800', color: 'white' }}>
              <CardContent>
                <Typography variant="h3" sx={{ fontWeight: 'bold', mb: 1 }}>
                  {statistics.pendingReports}
                </Typography>
                <Typography variant="body2">Pending Reports</Typography>
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} sm={6} md={4}>
            <Card sx={{ backgroundColor: '#9c27b0', color: 'white' }}>
              <CardContent>
                <Typography variant="h3" sx={{ fontWeight: 'bold', mb: 1 }}>
                  {statistics.pendingListings}
                </Typography>
                <Typography variant="body2">Pending Listings</Typography>
              </CardContent>
            </Card>
          </Grid>
        </Grid>

        {/* Tabs */}
        <Paper elevation={3} sx={{ borderRadius: 2 }}>
          <Tabs
            value={activeTab}
            onChange={(e, newValue) => setActiveTab(newValue)}
            sx={{
              borderBottom: 1,
              borderColor: 'divider',
              '& .MuiTab-root': {
                color: '#008080',
                '&.Mui-selected': {
                  color: '#008080',
                  fontWeight: 'bold'
                }
              },
              '& .MuiTabs-indicator': {
                backgroundColor: '#008080'
              }
            }}
          >
            <Tab 
              icon={
                <Badge badgeContent={statistics.pendingListings} color="error">
                  <PendingActions />
                </Badge>
              } 
              iconPosition="start" 
              label="Pending Listings" 
            />
            <Tab icon={<Report />} iconPosition="start" label="Reports" />
            <Tab icon={<People />} iconPosition="start" label="Users" />
            <Tab icon={<BarChart />} iconPosition="start" label="Statistics" />
          </Tabs>

          {/* Pending Listings Tab */}
          {activeTab === 0 && (
            <Box sx={{ p: 3 }}>
              {loading ? (
                <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
                  <CircularProgress />
                </Box>
              ) : (
                <TableContainer>
                  <Table>
                    <TableHead>
                      <TableRow>
                        <TableCell><strong>Listing ID</strong></TableCell>
                        <TableCell><strong>Title</strong></TableCell>
                        <TableCell><strong>Seller</strong></TableCell>
                        <TableCell><strong>Category</strong></TableCell>
                        <TableCell><strong>Price</strong></TableCell>
                        <TableCell><strong>Submitted</strong></TableCell>
                        <TableCell><strong>Actions</strong></TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {pendingListings.length === 0 ? (
                        <TableRow>
                          <TableCell colSpan={7} align="center">
                            <Typography variant="body2" color="text.secondary" sx={{ py: 2 }}>
                              No pending listings. All listings have been reviewed.
                            </Typography>
                          </TableCell>
                        </TableRow>
                      ) : (
                        pendingListings.map((listing) => (
                          <TableRow 
                            key={listing.id}
                            onClick={() => {
                              navigate(`/listings/${listing.id}`);
                            }}
                            sx={{
                              cursor: 'pointer',
                              '&:hover': {
                                backgroundColor: 'rgba(0, 128, 128, 0.05)'
                              }
                            }}
                          >
                            <TableCell>#{listing.id}</TableCell>
                            <TableCell>
                              <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                                {listing.title}
                              </Typography>
                              <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 0.5 }}>
                                {listing.description?.substring(0, 50)}...
                              </Typography>
                            </TableCell>
                            <TableCell>
                              <Typography variant="body2">{listing.sellerName}</Typography>
                              <Typography variant="caption" color="text.secondary">
                                {listing.sellerEmail}
                              </Typography>
                            </TableCell>
                            <TableCell>
                              <Chip
                                label={listing.category}
                                size="small"
                                sx={{ backgroundColor: '#008080', color: 'white' }}
                              />
                            </TableCell>
                            <TableCell>
                              <Typography variant="body2" sx={{ fontWeight: 'bold', color: '#008080' }}>
                                ${listing.price?.toFixed(2)}
                              </Typography>
                            </TableCell>
                            <TableCell>{formatDate(listing.createdAt)}</TableCell>
                            <TableCell>
                              <Box sx={{ display: 'flex', gap: 1 }}>
                                <IconButton
                                  size="small"
                                  color="success"
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    setListingToApprove(listing);
                                    setApproveDialogOpen(true);
                                  }}
                                  aria-label="approve listing"
                                >
                                  <Check />
                                </IconButton>
                                <IconButton
                                  size="small"
                                  color="error"
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    setListingToDeny(listing);
                                    setDenyDialogOpen(true);
                                  }}
                                  aria-label="deny listing"
                                >
                                  <Close />
                                </IconButton>
                              </Box>
                            </TableCell>
                          </TableRow>
                        ))
                      )}
                    </TableBody>
                  </Table>
                </TableContainer>
              )}
            </Box>
          )}

          {/* Reports Tab */}
          {activeTab === 1 && (
            <Box sx={{ p: 3 }}>
              {loading ? (
                <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
                  <CircularProgress />
                </Box>
              ) : (
                <TableContainer>
                  <Table>
                    <TableHead>
                      <TableRow>
                        <TableCell><strong>Report ID</strong></TableCell>
                        <TableCell><strong>Listing</strong></TableCell>
                        <TableCell><strong>Reporter</strong></TableCell>
                        <TableCell><strong>Reason</strong></TableCell>
                        <TableCell><strong>Status</strong></TableCell>
                        <TableCell><strong>Date</strong></TableCell>
                        <TableCell><strong>Actions</strong></TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {reports.length === 0 ? (
                        <TableRow>
                          <TableCell colSpan={7} align="center">
                            <Typography variant="body2" color="text.secondary" sx={{ py: 2 }}>
                              No reports found
                            </Typography>
                          </TableCell>
                        </TableRow>
                      ) : (
                        reports.map((report) => (
                          <TableRow 
                            key={report.id}
                            onClick={() => {
                              navigate(`/listings/${report.listingId}`);
                            }}
                            sx={{
                              cursor: 'pointer',
                              '&:hover': {
                                backgroundColor: 'rgba(0, 128, 128, 0.05)'
                              }
                            }}
                          >
                            <TableCell>#{report.id}</TableCell>
                            <TableCell>
                              <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                                {report.listingTitle}
                              </Typography>
                            </TableCell>
                            <TableCell>
                              <Typography variant="body2">{report.reporterName}</Typography>
                              <Typography variant="caption" color="text.secondary">
                                {report.reporterEmail}
                              </Typography>
                            </TableCell>
                            <TableCell>
                              <Chip
                                label={report.reason}
                                size="small"
                                color="warning"
                                variant="outlined"
                              />
                            </TableCell>
                            <TableCell>
                              <Chip
                                label={report.status}
                                size="small"
                                color={report.status === 'PENDING' ? 'warning' : 'success'}
                              />
                            </TableCell>
                            <TableCell>{formatDate(report.createdAt)}</TableCell>
                            <TableCell>
                              {report.status === 'PENDING' && (
                                <Box sx={{ display: 'flex', gap: 1 }}>
                                  <IconButton
                                    size="small"
                                    color="success"
                                    onClick={(e) => {
                                      e.stopPropagation();
                                      setSelectedReport(report);
                                      setResolveDialogOpen(true);
                                    }}
                                  >
                                    <CheckCircle />
                                  </IconButton>
                                  <IconButton
                                    size="small"
                                    color="error"
                                    onClick={(e) => {
                                      e.stopPropagation();
                                      setSelectedReport(report);
                                      setDeleteListingDialogOpen(true);
                                    }}
                                  >
                                    <Delete />
                                  </IconButton>
                                </Box>
                              )}
                            </TableCell>
                          </TableRow>
                        ))
                      )}
                    </TableBody>
                  </Table>
                </TableContainer>
              )}
            </Box>
          )}

          {/* Users Tab */}
          {activeTab === 2 && (
            <Box sx={{ p: 3 }}>
              {loading ? (
                <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
                  <CircularProgress />
                </Box>
              ) : (
                <TableContainer>
                  <Table>
                    <TableHead>
                      <TableRow>
                        <TableCell><strong>User ID</strong></TableCell>
                        <TableCell><strong>Name</strong></TableCell>
                        <TableCell><strong>Email</strong></TableCell>
                        <TableCell><strong>Role</strong></TableCell>
                        <TableCell><strong>Status</strong></TableCell>
                        <TableCell><strong>Listings</strong></TableCell>
                        <TableCell><strong>Joined</strong></TableCell>
                        <TableCell><strong>Actions</strong></TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {users.length === 0 ? (
                        <TableRow>
                          <TableCell colSpan={8} align="center">
                            <Typography variant="body2" color="text.secondary" sx={{ py: 2 }}>
                              No users found
                            </Typography>
                          </TableCell>
                        </TableRow>
                      ) : (
                        users.map((user) => (
                          <TableRow key={user.id}>
                            <TableCell>#{user.id}</TableCell>
                            <TableCell>
                              <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                                {user.firstName} {user.lastName}
                              </Typography>
                            </TableCell>
                            <TableCell>{user.email}</TableCell>
                            <TableCell>
                              <Chip
                                label={user.role}
                                size="small"
                                color={user.role === 'ADMIN' ? 'primary' : 'default'}
                              />
                            </TableCell>
                            <TableCell>
                              <Chip
                                label={user.status}
                                size="small"
                                color={user.status === 'ACTIVE' ? 'success' : 'error'}
                              />
                            </TableCell>
                            <TableCell>{user.listingsCount}</TableCell>
                            <TableCell>{formatDate(user.joinedAt)}</TableCell>
                            <TableCell>
                              <IconButton
                                size="small"
                                color={user.status === 'ACTIVE' ? 'error' : 'success'}
                                onClick={() => {
                                  setSelectedUser(user);
                                  setSuspendDialogOpen(true);
                                }}
                              >
                                {user.status === 'ACTIVE' ? <Block /> : <Check />}
                              </IconButton>
                            </TableCell>
                          </TableRow>
                        ))
                      )}
                    </TableBody>
                  </Table>
                </TableContainer>
              )}
            </Box>
          )}

          {/* Statistics Tab */}
          {activeTab === 3 && (
            <Box sx={{ p: 3 }}>
              <Grid container spacing={3}>
                {/* User Growth Over Time */}
                <Grid item xs={12} md={8}>
                  <Card>
                    <CardContent>
                      <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', color: '#008080' }}>
                        User Growth Over Time
                      </Typography>
                      <ResponsiveContainer width="100%" height={300}>
                        <LineChart
                          data={[
                            { month: 'Jan', users: 45 },
                            { month: 'Feb', users: 62 },
                            { month: 'Mar', users: 78 },
                            { month: 'Apr', users: 95 },
                            { month: 'May', users: 112 },
                            { month: 'Jun', users: 130 },
                            { month: 'Jul', users: 142 },
                            { month: 'Aug', users: 150 }
                          ]}
                          margin={{ top: 5, right: 30, left: 20, bottom: 5 }}
                        >
                          <CartesianGrid strokeDasharray="3 3" />
                          <XAxis dataKey="month" />
                          <YAxis />
                          <Tooltip />
                          <Legend />
                          <Line type="monotone" dataKey="users" stroke="#008080" strokeWidth={2} name="Total Users" />
                        </LineChart>
                      </ResponsiveContainer>
                    </CardContent>
                  </Card>
                </Grid>

                {/* Listing Status Distribution */}
                <Grid item xs={12} md={4}>
                  <Card>
                    <CardContent>
                      <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', color: '#008080' }}>
                        Listing Status Distribution
                      </Typography>
                      <ResponsiveContainer width="100%" height={300}>
                        <PieChart>
                          <Pie
                            data={[
                              { name: 'Active', value: statistics.activeListings || 0, color: '#008080' },
                              { name: 'Sold', value: statistics.soldListings || 0, color: '#4caf50' },
                              { name: 'Pending', value: statistics.pendingListings || 0, color: '#ff9800' }
                            ].filter(item => item.value > 0)}
                            cx="50%"
                            cy="50%"
                            labelLine={false}
                            label={({ percent }) => `${(percent * 100).toFixed(0)}%`}
                            outerRadius={80}
                            fill="#8884d8"
                            dataKey="value"
                          >
                            {[
                              { name: 'Active', value: statistics.activeListings || 0, color: '#008080' },
                              { name: 'Sold', value: statistics.soldListings || 0, color: '#4caf50' },
                              { name: 'Pending', value: statistics.pendingListings || 0, color: '#ff9800' }
                            ].filter(item => item.value > 0).map((entry, index) => (
                              <Cell key={`cell-${index}`} fill={entry.color} />
                            ))}
                          </Pie>
                          <Tooltip />
                          <Legend />
                        </PieChart>
                      </ResponsiveContainer>
                    </CardContent>
                  </Card>
                </Grid>

                {/* Activity Overview */}
                <Grid item xs={12} md={6}>
                  <Card>
                    <CardContent>
                      <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', color: '#008080' }}>
                        Activity Overview
                      </Typography>
                      <Box sx={{ mt: 2 }}>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2, pb: 2, borderBottom: 1, borderColor: 'divider' }}>
                          <Typography variant="body2">New Users (This Month)</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                            +{Math.floor(statistics.totalUsers * 0.15)}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2, pb: 2, borderBottom: 1, borderColor: 'divider' }}>
                          <Typography variant="body2">New Listings (This Month)</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                            +{Math.floor(statistics.totalListings * 0.25)}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2, pb: 2, borderBottom: 1, borderColor: 'divider' }}>
                          <Typography variant="body2">Resolved Reports (This Week)</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#4caf50' }}>
                            {statistics.totalReports - statistics.pendingReports}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                          <Typography variant="body2">Approval Rate</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                            {statistics.pendingListings > 0 
                              ? Math.round((statistics.totalListings / (statistics.totalListings + statistics.pendingListings)) * 100)
                              : 100}%
                          </Typography>
                        </Box>
                      </Box>
                    </CardContent>
                  </Card>
                </Grid>

                {/* Quick Statistics */}
                <Grid item xs={12} md={6}>
                  <Card>
                    <CardContent>
                      <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', color: '#008080' }}>
                        Quick Statistics
                      </Typography>
                      <Box sx={{ mt: 2 }}>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2, pb: 2, borderBottom: 1, borderColor: 'divider' }}>
                          <Typography variant="body2">Active Users</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                            {statistics.activeUsers}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2, pb: 2, borderBottom: 1, borderColor: 'divider' }}>
                          <Typography variant="body2">Active Listings</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                            {statistics.activeListings}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2, pb: 2, borderBottom: 1, borderColor: 'divider' }}>
                          <Typography variant="body2">Resolved Reports</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#4caf50' }}>
                            {statistics.totalReports - statistics.pendingReports}
                          </Typography>
                        </Box>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                          <Typography variant="body2">Suspended Users</Typography>
                          <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#ff9800' }}>
                            {statistics.totalUsers - statistics.activeUsers}
                          </Typography>
                        </Box>
                      </Box>
                    </CardContent>
                  </Card>
                </Grid>
              </Grid>
            </Box>
          )}
        </Paper>

        {/* Resolve Report Dialog */}
        <Dialog
          open={resolveDialogOpen}
          onClose={() => {
            setResolveDialogOpen(false);
            setSelectedReport(null);
          }}
        >
          <DialogTitle>Resolve Report</DialogTitle>
          <DialogContent>
            <DialogContentText>
              Are you sure you want to resolve this report? This will mark it as resolved without taking any action on the listing.
            </DialogContentText>
            {selectedReport && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="body2" color="text.secondary">
                  <strong>Listing:</strong> {selectedReport.listingTitle}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  <strong>Reason:</strong> {selectedReport.reason}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  <strong>Description:</strong> {selectedReport.description}
                </Typography>
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setResolveDialogOpen(false);
                setSelectedReport(null);
              }}
              sx={{ color: '#008080' }}
            >
              Cancel
            </Button>
            <Button
              onClick={() => handleResolveReport(selectedReport?.id, 'resolve')}
              variant="contained"
              sx={{
                backgroundColor: '#008080',
                '&:hover': {
                  backgroundColor: '#006666'
                }
              }}
            >
              Resolve
            </Button>
          </DialogActions>
        </Dialog>

        {/* Suspend User Dialog */}
        <Dialog
          open={suspendDialogOpen}
          onClose={() => {
            setSuspendDialogOpen(false);
            setSelectedUser(null);
          }}
        >
          <DialogTitle>
            {selectedUser?.status === 'ACTIVE' ? 'Suspend User' : 'Activate User'}
          </DialogTitle>
          <DialogContent>
            <DialogContentText>
              {selectedUser?.status === 'ACTIVE'
                ? `Are you sure you want to suspend ${selectedUser?.firstName} ${selectedUser?.lastName}? They will not be able to access the platform.`
                : `Are you sure you want to activate ${selectedUser?.firstName} ${selectedUser?.lastName}? They will regain access to the platform.`}
            </DialogContentText>
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setSuspendDialogOpen(false);
                setSelectedUser(null);
              }}
              sx={{ color: '#008080' }}
            >
              Cancel
            </Button>
            <Button
              onClick={() => handleSuspendUser(selectedUser?.id, selectedUser?.status === 'ACTIVE')}
              variant="contained"
              color={selectedUser?.status === 'ACTIVE' ? 'error' : 'success'}
              sx={{
                backgroundColor: selectedUser?.status === 'ACTIVE' ? '#f44336' : '#008080',
                '&:hover': {
                  backgroundColor: selectedUser?.status === 'ACTIVE' ? '#d32f2f' : '#006666'
                }
              }}
            >
              {selectedUser?.status === 'ACTIVE' ? 'Suspend' : 'Activate'}
            </Button>
          </DialogActions>
        </Dialog>

        {/* Delete Listing Dialog */}
        <Dialog
          open={deleteListingDialogOpen}
          onClose={() => {
            setDeleteListingDialogOpen(false);
            setSelectedReport(null);
          }}
        >
          <DialogTitle>Delete Listing</DialogTitle>
          <DialogContent>
            <DialogContentText>
              Are you sure you want to delete this listing? This action cannot be undone. The report will be marked as resolved.
            </DialogContentText>
            {selectedReport && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="body2" color="text.secondary">
                  <strong>Listing:</strong> {selectedReport.listingTitle}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  <strong>Reason:</strong> {selectedReport.reason}
                </Typography>
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setDeleteListingDialogOpen(false);
                setSelectedReport(null);
              }}
              sx={{ color: '#008080' }}
            >
              Cancel
            </Button>
            <Button
              onClick={() => handleDeleteListing(selectedReport?.id)}
              variant="contained"
              color="error"
              sx={{
                backgroundColor: '#f44336',
                '&:hover': {
                  backgroundColor: '#d32f2f'
                }
              }}
            >
              Delete
            </Button>
          </DialogActions>
        </Dialog>

        {/* Approve Listing Dialog */}
        <Dialog
          open={approveDialogOpen}
          onClose={() => {
            setApproveDialogOpen(false);
            setListingToApprove(null);
          }}
        >
          <DialogTitle>Approve Listing</DialogTitle>
          <DialogContent>
            <DialogContentText>
              Are you sure you want to approve this listing? It will be published and visible to all users.
            </DialogContentText>
            {listingToApprove && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="body2" color="text.secondary">
                  <strong>Title:</strong> {listingToApprove.title}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  <strong>Seller:</strong> {listingToApprove.sellerName}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  <strong>Price:</strong> ${listingToApprove.price?.toFixed(2)}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  <strong>Category:</strong> {listingToApprove.category}
                </Typography>
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setApproveDialogOpen(false);
                setListingToApprove(null);
              }}
              sx={{ color: '#008080' }}
            >
              Cancel
            </Button>
            <Button
              onClick={() => handleApproveListing(listingToApprove?.id)}
              variant="contained"
              sx={{
                backgroundColor: '#008080',
                '&:hover': {
                  backgroundColor: '#006666'
                }
              }}
            >
              Approve
            </Button>
          </DialogActions>
        </Dialog>

        {/* View Listing Dialog */}
        <Dialog
          open={viewListingDialogOpen}
          onClose={() => {
            setViewListingDialogOpen(false);
            setSelectedListingForView(null);
          }}
          maxWidth="md"
          fullWidth
        >
          <DialogTitle>View Listing Details</DialogTitle>
          <DialogContent>
            {selectedListingForView && (
              <Box sx={{ mt: 2 }}>
                <Grid container spacing={2}>
                  <Grid item xs={12}>
                    <Typography variant="h5" sx={{ fontWeight: 'bold', color: '#008080', mb: 2 }}>
                      {selectedListingForView.title}
                    </Typography>
                  </Grid>
                  {selectedListingForView.primaryImage && (
                    <Grid item xs={12}>
                      <Box
                        component="img"
                        src={selectedListingForView.primaryImage}
                        alt={selectedListingForView.title}
                        sx={{
                          width: '100%',
                          maxHeight: 400,
                          objectFit: 'cover',
                          borderRadius: 2
                        }}
                      />
                    </Grid>
                  )}
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Price</Typography>
                    <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#008080' }}>
                      ${selectedListingForView.price?.toFixed(2)}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Category</Typography>
                    <Chip
                      label={selectedListingForView.category}
                      size="small"
                      sx={{ backgroundColor: '#008080', color: 'white', mt: 0.5 }}
                    />
                  </Grid>
                  <Grid item xs={12}>
                    <Typography variant="body2" color="text.secondary">Description</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5 }}>
                      {selectedListingForView.description}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Seller</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5 }}>
                      {selectedListingForView.sellerName}
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      {selectedListingForView.sellerEmail}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Submitted</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5 }}>
                      {formatDate(selectedListingForView.createdAt)}
                    </Typography>
                  </Grid>
                </Grid>
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setViewListingDialogOpen(false);
                setSelectedListingForView(null);
              }}
              sx={{ color: '#008080' }}
            >
              Close
            </Button>
            {selectedListingForView && (
              <>
                <Button
                  onClick={() => {
                    setListingToDeny(selectedListingForView);
                    setViewListingDialogOpen(false);
                    setDenyDialogOpen(true);
                  }}
                  variant="outlined"
                  color="error"
                >
                  Deny
                </Button>
                <Button
                  onClick={() => {
                    setListingToApprove(selectedListingForView);
                    setViewListingDialogOpen(false);
                    setApproveDialogOpen(true);
                  }}
                  variant="contained"
                  sx={{
                    backgroundColor: '#008080',
                    '&:hover': {
                      backgroundColor: '#006666'
                    }
                  }}
                >
                  Approve
                </Button>
              </>
            )}
          </DialogActions>
        </Dialog>

        {/* View Report Dialog */}
        <Dialog
          open={viewReportDialogOpen}
          onClose={() => {
            setViewReportDialogOpen(false);
            setSelectedReportForView(null);
          }}
          maxWidth="md"
          fullWidth
        >
          <DialogTitle>View Report Details</DialogTitle>
          <DialogContent>
            {selectedReportForView && (
              <Box sx={{ mt: 2 }}>
                <Grid container spacing={2}>
                  <Grid item xs={12}>
                    <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 2 }}>
                      Report #{selectedReportForView.id}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Reported Listing</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5, fontWeight: 'medium' }}>
                      {selectedReportForView.listingTitle}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Status</Typography>
                    <Chip
                      label={selectedReportForView.status}
                      size="small"
                      color={selectedReportForView.status === 'PENDING' ? 'warning' : 'success'}
                      sx={{ mt: 0.5 }}
                    />
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Reporter</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5 }}>
                      {selectedReportForView.reporterName}
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      {selectedReportForView.reporterEmail}
                    </Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="body2" color="text.secondary">Date Reported</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5 }}>
                      {formatDate(selectedReportForView.createdAt)}
                    </Typography>
                  </Grid>
                  <Grid item xs={12}>
                    <Typography variant="body2" color="text.secondary">Reason</Typography>
                    <Chip
                      label={selectedReportForView.reason}
                      size="small"
                      color="warning"
                      variant="outlined"
                      sx={{ mt: 0.5 }}
                    />
                  </Grid>
                  <Grid item xs={12}>
                    <Typography variant="body2" color="text.secondary">Description</Typography>
                    <Typography variant="body1" sx={{ mt: 0.5 }}>
                      {selectedReportForView.description || 'No additional details provided.'}
                    </Typography>
                  </Grid>
                </Grid>
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setViewReportDialogOpen(false);
                setSelectedReportForView(null);
              }}
              sx={{ color: '#008080' }}
            >
              Close
            </Button>
            {selectedReportForView && selectedReportForView.status === 'PENDING' && (
              <>
                <Button
                  onClick={() => {
                    setSelectedReport(selectedReportForView);
                    setViewReportDialogOpen(false);
                    setDeleteListingDialogOpen(true);
                  }}
                  variant="outlined"
                  color="error"
                >
                  Delete Listing
                </Button>
                <Button
                  onClick={() => {
                    setSelectedReport(selectedReportForView);
                    setViewReportDialogOpen(false);
                    setResolveDialogOpen(true);
                  }}
                  variant="contained"
                  sx={{
                    backgroundColor: '#008080',
                    '&:hover': {
                      backgroundColor: '#006666'
                    }
                  }}
                >
                  Resolve Report
                </Button>
              </>
            )}
          </DialogActions>
        </Dialog>

        {/* Deny Listing Dialog */}
        <Dialog
          open={denyDialogOpen}
          onClose={() => {
            setDenyDialogOpen(false);
            setListingToDeny(null);
          }}
          maxWidth="sm"
          fullWidth
        >
          <DialogTitle>Deny Listing</DialogTitle>
          <DialogContent>
            <DialogContentText sx={{ mb: 2 }}>
              Are you sure you want to deny this listing? The seller will be notified. You can optionally provide a reason.
            </DialogContentText>
            {listingToDeny && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                  <strong>Title:</strong> {listingToDeny.title}
                </Typography>
                <TextField
                  fullWidth
                  multiline
                  rows={3}
                  label="Reason for denial (optional)"
                  placeholder="e.g., Inappropriate content, incomplete information..."
                  variant="outlined"
                  id="deny-reason"
                />
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button
              onClick={() => {
                setDenyDialogOpen(false);
                setListingToDeny(null);
              }}
              sx={{ color: '#008080' }}
            >
              Cancel
            </Button>
            <Button
              onClick={() => {
                const reason = document.getElementById('deny-reason')?.value || '';
                handleDenyListing(listingToDeny?.id, reason);
              }}
              variant="contained"
              color="error"
              sx={{
                backgroundColor: '#f44336',
                '&:hover': {
                  backgroundColor: '#d32f2f'
                }
              }}
            >
              Deny
            </Button>
          </DialogActions>
        </Dialog>
      </Container>
    </Box>
  );
};

export default AdminPanelPage;

