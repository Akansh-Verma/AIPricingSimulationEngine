import { RouterProvider, createBrowserRouter, Navigate } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { Toaster } from 'sonner'
import { AppShell } from './components/layout/AppShell'
import { LoginPage } from './features/auth/LoginPage'
import { DashboardPage } from './features/dashboard/DashboardPage'
import { FileLibraryPage } from './features/files/FileLibraryPage'
import { ComparisonPage } from './features/comparisons/ComparisonPage'
import { AuditPage } from './features/audit/AuditPage'
import { HealthPage } from './features/health/HealthPage'
import { UploadPage } from './features/files/UploadPage'
import { ScenarioDetailsPage } from './features/comparisons/ScenarioDetailsPage'

const client = new QueryClient()

const router = createBrowserRouter([
  { path: '/login', element: <LoginPage /> },
  {
    path: '/',
    element: <ProtectedRoute><AppShell /></ProtectedRoute>,
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },
      { path: 'dashboard', element: <DashboardPage /> },
      { path: 'files', element: <FileLibraryPage /> },
      { path: 'upload', element: <UploadPage /> },
      { path: 'compare', element: <ComparisonPage /> },
      { path: 'details', element: <ScenarioDetailsPage /> },
      { path: 'audit', element: <AuditPage /> },
      { path: 'health', element: <HealthPage /> },
    ],
  },
])

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const token = localStorage.getItem('accessToken')
  return token ? <>{children}</> : <Navigate to="/login" replace />
}

function App() {
  return (
    <QueryClientProvider client={client}>
      <RouterProvider router={router} />
      <Toaster position="top-right" richColors />
    </QueryClientProvider>
  )
}

export default App
