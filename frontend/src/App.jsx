import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './components/layout/ProtectedRoute.jsx';
import AppLayout from './components/layout/AppLayout.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import LandingPage from './pages/LandingPage.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Appointments from './pages/Appointments.jsx';
import AppointmentDetails from './pages/AppointmentDetails.jsx';
import Patients from './pages/Patients.jsx';
import PatientDetails from './pages/PatientDetails.jsx';
import MissedCalls from './pages/MissedCalls.jsx';
import Conversations from './pages/Conversations.jsx';
import IvrLogs from './pages/IvrLogs.jsx';
import Settings from './pages/Settings.jsx';
import Profile from './pages/Profile.jsx';
import ClinicProfile from './pages/ClinicProfile.jsx';
import Support from './pages/Support.jsx';
import BookingSimulator from './pages/BookingSimulator.jsx';
import DoctorSchedule from './pages/DoctorSchedule.jsx';

// Admin Pages
import AdminDashboard from './pages/admin/AdminDashboard.jsx';
import Clinics from './pages/admin/Clinics.jsx';
import ClinicDetails from './pages/admin/ClinicDetails.jsx';
import Subscriptions from './pages/admin/Subscriptions.jsx';
import RevenueDashboard from './pages/admin/RevenueDashboard.jsx';
import { useAuth } from './context/AuthContext.jsx';

const HomeRedirect = () => {
  const { user } = useAuth();
  if (user?.role === 'SUPER_ADMIN') {
    return <Navigate to="/admin" replace />;
  }
  return <Dashboard />;
};

const CatchAllRedirect = () => {
  const { isAuthenticated } = useAuth();
  return <Navigate to={isAuthenticated ? "/dashboard" : "/"} replace />;
};

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      
      {/* Protected Clinic Routes */}
      <Route element={<ProtectedRoute allowedRoles={['CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN']} />}>
        <Route element={<AppLayout />}>
          <Route path="/dashboard" element={<HomeRedirect />} />
          <Route path="appointments" element={<Appointments />} />
          <Route path="appointments/:id" element={<AppointmentDetails />} />
          <Route path="patients" element={<Patients />} />
          <Route path="patients/:id" element={<PatientDetails />} />
          <Route path="conversations" element={<Conversations />} />
          <Route path="missed-calls" element={<MissedCalls defaultFilter="ALL_EXCEPT_CALLBACKS" hideFilters={true} />} />
          <Route path="pending-callbacks" element={<MissedCalls defaultFilter="CALLBACK_REQUESTED" title="Pending Callbacks" hideFilters={true} />} />
          <Route path="ivr-logs" element={<IvrLogs />} />
          <Route path="doctor-schedule" element={<DoctorSchedule />} />
          <Route path="booking-simulator" element={<BookingSimulator />} />
          <Route path="settings" element={<Settings />} />
          <Route path="clinic-profile" element={<ClinicProfile />} />
          <Route path="profile" element={<Profile />} />
          <Route path="support" element={<Support />} />
        </Route>
      </Route>

      {/* Protected Admin Routes */}
      <Route path="/admin" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']} />}>
        <Route element={<AppLayout />}>
          <Route index element={<AdminDashboard />} />
          <Route path="clinics" element={<Clinics />} />
          <Route path="clinics/:id" element={<ClinicDetails />} />
          <Route path="subscriptions" element={<Subscriptions />} />
          <Route path="revenue" element={<RevenueDashboard />} />
        </Route>
      </Route>

      <Route path="*" element={<CatchAllRedirect />} />
    </Routes>
  );
}
