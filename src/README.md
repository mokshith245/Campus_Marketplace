# Campus Marketplace – Frontend Documentation

A modern React-based frontend application for the Campus Marketplace platform, built with Vite, Material-UI, and Redux Toolkit.

##  Overview

The Campus Marketplace frontend is a single-page application (SPA) that provides a complete user interface for students to buy and sell items within their university community. It features a responsive design, real-time interactions, and an intuitive user experience.

### Key Features

- ✅ **Responsive Material-UI Design** - Modern, mobile-first interface
- ✅ **JWT-based Authentication** - Secure user authentication and authorization
- ✅ **Advanced Search & Filtering** - Search listings with multiple filters
- ✅ **AI Chatbot** - Intelligent product search using natural language
- ✅ **Real-time Messaging** - Chat with buyers and sellers
- ✅ **Shopping Cart & Favorites** - Save items for later
- ✅ **Admin Dashboard** - Analytics and management tools
- ✅ **Image Upload** - Upload and manage listing images
- ✅ **Toast Notifications** - User feedback and alerts
- ✅ **Form Validation** - Comprehensive input validation

##  Technology Stack

### Core Framework
- **React 18** - UI library
- **Vite 7** - Build tool and dev server
- **React Router DOM 6** - Client-side routing

### State Management
- **Redux Toolkit** - Global state management
- **React Context API** - Authentication context

### UI & Styling
- **Material-UI (MUI) 5** - Component library
- **Emotion** - CSS-in-JS styling
- **CSS Modules** - Component-scoped styles

### Data Visualization
- **Recharts** - Charts and graphs for admin dashboard

### Forms & Validation
- **React Hook Form** - Form handling
- **Custom validation utilities** - Input validation

### HTTP & API
- **Axios** - HTTP client with interceptors
- **Request/Response interceptors** - Token management and error handling

### Utilities
- **React Toastify** - Toast notifications
- **use-debounce** - Debounced search inputs

##  Project Structure

```
src/
├── components/              # Reusable React components
│   ├── auth/               # Authentication components
│   │   ├── LoginForm.jsx
│   │   └── SignUpForm.jsx
│   ├── chat/               # Chat components
│   │   ├── AIChatBot.jsx   # AI-powered search chatbot
│   │   └── ConversationChat.jsx
│   └── common/             # Common/shared components
│       ├── Navbar.jsx      # Main navigation bar
│       ├── ProtectedRoute.jsx
│       ├── LoadingSpinner.jsx
│       ├── ErrorMessage.jsx
│       ├── CartIcon.jsx
│       ├── FavoriteIcon.jsx
│       ├── ReportListingDialog.jsx
│       └── SampleChart.jsx
│
├── pages/                  # Page components (routes)
│   ├── HomePage.jsx        # Main marketplace page
│   ├── LoginPage.jsx
│   ├── SignUpPage.jsx
│   ├── DashboardPage.jsx
│   ├── ListingDetailPage.jsx
│   ├── CreateListingPage.jsx
│   ├── MyListingsPage.jsx
│   ├── CartPage.jsx
│   ├── FavoritesPage.jsx
│   ├── ConversationsPage.jsx
│   ├── ChatPage.jsx
│   ├── AdminPanelPage.jsx
│   ├── EventsPage.jsx
│   ├── EventDetailPage.jsx
│   ├── ForgotPasswordPage.jsx
│   ├── ResetPasswordPage.jsx
│   ├── VerifyEmailPage.jsx
│   └── VerifyEmailPendingPage.jsx
│
├── services/               # API service layer
│   ├── api.js             # Axios instance with interceptors
│   ├── authService.js     # Authentication API calls
│   ├── listingService.js  # Listings API calls
│   ├── chatService.js     # AI chatbot service
│   ├── messageService.js  # Messaging API calls
│   └── adminService.js    # Admin API calls
│
├── store/                  # Redux store
│   ├── store.js           # Redux store configuration
│   └── slices/            # Redux slices
│       ├── cartSlice.js   # Shopping cart state
│       └── favoritesSlice.js  # Favorites state
│
├── context/                # React Context providers
│   └── AuthContext.jsx    # Authentication context
│
├── hooks/                  # Custom React hooks
│   └── useAuth.js         # Authentication hook
│
├── utils/                  # Utility functions
│   ├── constants.js       # App constants
│   └── validation.js      # Validation helpers
│
├── App.jsx                 # Main app component with routes
├── App.module.css         # App-level styles
├── index.jsx              # Application entry point
└── index.css              # Global styles
```

##  Prerequisites

### Required
- **Node.js** 18+ and npm
- Modern web browser (Chrome, Firefox, Safari, Edge)

### Optional (for full features)
- Backend API server running (see main README for backend setup)
- AWS S3 bucket (for image uploads in production)

##  Quick Start

### 1. Install Dependencies

```bash
npm install
```

### 2. Configuration

The frontend uses environment variables for configuration. Create a `.env` file in the root directory (optional):

```env
# API Configuration
VITE_API_URL=http://localhost:8080/api
VITE_TENANT_ID=sjsu
VITE_CAMPUS_EMAIL_DOMAIN=@sjsu.edu
```

**Default values** (if `.env` is not provided):
- `VITE_API_URL`: `http://localhost:8080/api`
- `VITE_TENANT_ID`: `sjsu`
- `VITE_CAMPUS_EMAIL_DOMAIN`: `@sjsu.edu`

These defaults are defined in `src/utils/constants.js`.

### 3. Run Development Server

```bash
npm run dev
```

The application will be available at: **http://localhost:3000**

> **Note**: The dev server runs on port 3000 (configured in `vite.config.js`), not the default Vite port 5173.

### 4. Build for Production

```bash
npm run build
```

The production build will be in the `build/` directory (configured in `vite.config.js`).

### 5. Preview Production Build

```bash
npm run preview
```

##  Frontend Routes

### Public Routes (No Authentication Required)

| Route | Component | Description |
|-------|-----------|-------------|
| `/` | `HomePage` | Main marketplace with listings, search, and filters |
| `/login` | `LoginPage` | User login |
| `/signup` | `SignUpPage` | User registration |
| `/events` | `EventsPage` | Browse campus events |
| `/events/:id` | `EventDetailPage` | Event details |
| `/listings/:id` | `ListingDetailPage` | View listing details |
| `/forgot-password` | `ForgotPasswordPage` | Request password reset |
| `/reset-password` | `ResetPasswordPage` | Reset password form |
| `/verify-email` | `VerifyEmailPage` | Email verification |
| `/verify-email-pending` | `VerifyEmailPendingPage` | Email verification pending |

### Protected Routes (Authentication Required)

| Route | Component | Description |
|-------|-----------|-------------|
| `/dashboard` | `DashboardPage` | User dashboard |
| `/my-listings` | `MyListingsPage` | Manage your listings |
| `/listings/create` | `CreateListingPage` | Create new listing |
| `/cart` | `CartPage` | Shopping cart |
| `/favorites` | `FavoritesPage` | Saved favorites |
| `/messages` | `ConversationsPage` | Conversations list |
| `/messages/:listingId` | `ChatPage` | Chat with seller/buyer |
| `/admin` | `AdminPanelPage` | Admin panel (Admin role only) |

##  Architecture Overview

### State Management

The application uses a hybrid approach:

1. **Redux Toolkit** - For global state:
   - Shopping cart (`cartSlice`)
   - Favorites (`favoritesSlice`)

2. **React Context** - For authentication:
   - User authentication state
   - Login/logout functions
   - User profile data

3. **Local State** - For component-specific state:
   - Form inputs
   - UI toggles
   - Loading states

### API Integration

The frontend communicates with the backend through:

1. **Axios Instance** (`src/services/api.js`):
   - Base URL configuration
   - Request interceptors (adds JWT token)
   - Response interceptors (handles 401 errors)
   - Multi-tenant support (X-Tenant-ID header)

2. **Service Layer** (`src/services/`):
   - `authService.js` - Authentication endpoints
   - `listingService.js` - Listing CRUD operations
   - `messageService.js` - Messaging endpoints
   - `adminService.js` - Admin endpoints
   - `chatService.js` - AI chatbot logic

### Authentication Flow

1. User logs in via `LoginForm`
2. Backend returns JWT token
3. Token stored in `localStorage`
4. Token added to all API requests via Axios interceptor
5. Protected routes check authentication via `ProtectedRoute` component
6. On 401 error, user is redirected to login

### Multi-Tenant Support

The frontend supports multi-tenant architecture:
- Tenant ID configured via `VITE_TENANT_ID` environment variable
- Tenant ID sent in `X-Tenant-ID` header with all API requests
- Default tenant: `sjsu`

##  UI Components

### Material-UI Components

The application extensively uses Material-UI components:
- **Layout**: `Container`, `Box`, `Grid`, `Paper`
- **Navigation**: `AppBar`, `Toolbar`, `Drawer`, `Tabs`
- **Forms**: `TextField`, `Select`, `Button`, `Checkbox`, `Slider`
- **Feedback**: `Alert`, `Snackbar`, `Dialog`, `CircularProgress`
- **Data Display**: `Card`, `Chip`, `Avatar`, `Badge`
- **Charts**: Custom charts using Recharts

### Custom Components

- **Navbar** - Responsive navigation with mobile drawer
- **ProtectedRoute** - Route guard for authentication
- **AIChatBot** - Floating chatbot for intelligent search
- **CartIcon** - Shopping cart icon with item count badge
- **FavoriteIcon** - Favorite button with toggle state

##  Authentication

### Features

- JWT token-based authentication
- Token stored in `localStorage`
- Automatic token refresh (if implemented)
- Protected routes with redirect to login
- Role-based access control (Admin vs User)

### Auth Context

The `AuthContext` provides:
- `user` - Current user object
- `login(email, password)` - Login function
- `register(userData)` - Registration function
- `logout()` - Logout function
- `isAuthenticated()` - Check if user is logged in
- `mockLogin()` - Development mock login
- `mockAdminLogin()` - Development mock admin login

### Usage Example

```javascript
import { useAuth } from '../hooks/useAuth';

function MyComponent() {
  const { user, isAuthenticated, logout } = useAuth();
  
  if (!isAuthenticated()) {
    return <div>Please log in</div>;
  }
  
  return (
    <div>
      <p>Welcome, {user?.firstName}!</p>
      <button onClick={logout}>Logout</button>
    </div>
  );
}
```

##  Shopping Features

### Shopping Cart

- Redux slice: `cartSlice`
- Persisted in `localStorage`
- Add/remove items
- Update quantities
- Clear cart

### Favorites

- Redux slice: `favoritesSlice`
- Persisted in `localStorage`
- Add/remove favorites
- View favorites page

##  AI Chatbot

The AI Chatbot (`AIChatBot.jsx`) provides intelligent product search:

- **Natural Language Processing**: Understands user queries
- **Smart Search**: Extracts category, price range, condition from queries
- **Interactive Results**: Displays search results as clickable buttons
- **Floating UI**: Always accessible via floating action button

### Usage

The chatbot is integrated into `HomePage` and receives the listings data as props.

##  Admin Dashboard

The Admin Panel (`AdminPanelPage.jsx`) includes:

- **User Management**: View and manage users
- **Listing Approval**: Approve/reject pending listings
- **Report Management**: Handle user reports
- **Statistics Dashboard**:
  - User Growth Over Time (Line Chart)
  - Listing Status Distribution (Pie Chart)
  - Activity Overview
  - Quick Statistics

Charts are built using **Recharts** library.

##  Deployment

### AWS S3 Static Website Hosting + CloudFront CDN

The frontend is deployed on AWS using:

1. **S3 Static Website Hosting** - Hosts the built files
2. **CloudFront CDN** - Content delivery network for fast global access

### Deployment Steps

#### 1. Build the Application

```bash
npm run build
```

This creates a `build/` directory with production-ready files.

#### 2. Create S3 Bucket

```bash
aws s3 mb s3://your-bucket-name
```

#### 3. Enable Static Website Hosting

```bash
aws s3 website s3://your-bucket-name \
  --index-document index.html \
  --error-document index.html
```

> **Note**: Use `index.html` for error document to support React Router client-side routing.

#### 4. Upload Build Files

```bash
aws s3 sync build/ s3://your-bucket-name --delete
```

#### 5. Configure Bucket Policy

The bucket needs public read access for static website hosting. Create a bucket policy:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "PublicReadGetObject",
      "Effect": "Allow",
      "Principal": "*",
      "Action": "s3:GetObject",
      "Resource": "arn:aws:s3:::your-bucket-name/*"
    }
  ]
}
```

#### 6. Create CloudFront Distribution

1. Go to AWS CloudFront Console
2. Create a new distribution
3. **Origin**: Use the S3 website endpoint (not REST API endpoint)
   - Format: `your-bucket-name.s3-website-us-east-1.amazonaws.com`
4. **Default Root Object**: `index.html`
5. **Error Pages**: Configure 404 errors to return `index.html` (status code 200)
   - This is crucial for React Router to work correctly
6. **Custom Domain** (optional): Add your domain
7. **SSL Certificate**: Request via AWS Certificate Manager (ACM)

#### 7. Configure Cache Behaviors

- **HTML files** (`*.html`): Short TTL (e.g., 0 seconds) or no cache
- **Static assets** (`*.js`, `*.css`, `*.png`, etc.): Longer TTL (e.g., 31536000 seconds)

#### 8. Environment Variables for Production

Create `.env.production`:

```env
VITE_API_URL=https://api.yourdomain.com/api
VITE_TENANT_ID=sjsu
VITE_CAMPUS_EMAIL_DOMAIN=@sjsu.edu
```

Rebuild after updating environment variables:

```bash
npm run build
```

#### 9. Deploy Updates

```bash
# Build
npm run build

# Upload to S3
aws s3 sync build/ s3://your-bucket-name --delete

# Invalidate CloudFront cache (optional, for immediate updates)
aws cloudfront create-invalidation \
  --distribution-id YOUR_DISTRIBUTION_ID \
  --paths "/*"
```


### Deployment Checklist

- [ ] S3 bucket created and configured for static website hosting
- [ ] Build files uploaded to S3
- [ ] Bucket policy configured for public read access
- [ ] CloudFront distribution created
- [ ] CloudFront origin points to S3 website endpoint
- [ ] Error pages configured (404 → index.html)
- [ ] Custom domain configured (optional)
- [ ] SSL certificate installed via ACM
- [ ] Environment variables set for production API URL
- [ ] CORS settings updated on backend for production domain
- [ ] CloudFront cache invalidation configured for deployments


**Solutions**:
- Verify backend is running 
- Check `VITE_API_URL` in `.env` or `src/utils/constants.js`
- Check browser console for CORS errors
- Verify backend CORS configuration allows frontend origin

#### 3. 401 Unauthorized Errors

**Problem**: User is logged out unexpectedly.

**Solutions**:
- Check if JWT token exists in `localStorage`
- Verify token hasn't expired
- Check backend token validation
- Clear `localStorage` and log in again

#### 4. React Router 404 Errors in Production

**Problem**: Direct URL access or refresh shows 404.

**Solution**: Configure CloudFront/S3 to return `index.html` for all routes (see Deployment section).

#### 5. Images Not Loading

**Problem**: Listing images don't display.

**Solutions**:
- Check image URLs in API responses
- Verify AWS S3 bucket permissions
- Check CORS configuration on S3 bucket
- Verify image upload functionality

#### 6. Build Errors

**Problem**: `npm run build` fails.

**Solutions**:
- Clear `node_modules` and reinstall: `rm -rf node_modules package-lock.json && npm install`
- Check for syntax errors in code
- Verify all environment variables are set
- Check Vite configuration

#### 7. Material-UI Styling Issues

**Problem**: Components not styled correctly.

**Solutions**:
- Verify MUI theme provider is set up in `index.jsx`
- Check if `CssBaseline` is imported
- Verify Emotion dependencies are installed

##  Development Workflow

### Running in Development Mode

```bash
npm run dev
```

- Hot Module Replacement (HMR) enabled
- Fast refresh for React components
- Source maps for debugging

### Code Structure Guidelines

1. **Components**: Keep components small and focused
2. **Services**: All API calls go through service layer
3. **State**: Use Redux for global state, Context for auth, local state for UI
4. **Styling**: Prefer Material-UI `sx` prop, use CSS Modules for complex styles
5. **Routing**: Define all routes in `App.jsx`

### Git Workflow

- Work on feature branches: `dev/frontend-*`
- Commit frequently with descriptive messages
- Test locally before pushing
- Follow team's code review process

##  Development Notes

- Frontend uses `localStorage` for cart and favorites persistence
- Mock data is used when backend is unavailable (graceful degradation)
- Multi-tenant routing works via `X-Tenant-ID` header
- Email verification required for full authentication flow
- Admin panel accessible only to users with `ADMIN` role
- AI chatbot uses mock service (can be integrated with OpenAI API)

##  Future Enhancements

- [ ] Real-time messaging with WebSockets
- [ ] Push notifications
- [ ] Progressive Web App (PWA) support
- [ ] Offline mode with service workers
- [ ] Advanced image optimization
- [ ] Dark mode theme
- [ ] Internationalization (i18n)
- [ ] Unit and integration tests
- [ ] E2E testing with Cypress/Playwright
- [ ] Performance monitoring
- [ ] Error tracking (Sentry)

##  Additional Resources

- [React Documentation](https://react.dev/)
- [Vite Documentation](https://vitejs.dev/)
- [Material-UI Documentation](https://mui.com/)
- [Redux Toolkit Documentation](https://redux-toolkit.js.org/)
- [React Router Documentation](https://reactrouter.com/)
- [Recharts Documentation](https://recharts.org/)
