import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './components/layout/ProtectedRoute.jsx';
import AppLayout from './components/layout/AppLayout.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Appointments from './pages/Appointments.jsx';
import AppointmentDetails from './pages/AppointmentDetails.jsx';
import Patients from './pages/Patients.jsx';
import MissedCalls from './pages/MissedCalls.jsx';
import IvrLogs from './pages/IvrLogs.jsx';
import Settings from './pages/Settings.jsx';
import Profile from './pages/Profile.jsx';
import Support from './pages/Support.jsx';
import BookingSimulator from './pages/BookingSimulator.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="appointments" element={<Appointments />} />
          <Route path="appointments/:id" element={<AppointmentDetails />} />
          <Route path="patients" element={<Patients />} />
          <Route path="missed-calls" element={<MissedCalls />} />
          <Route path="ivr-logs" element={<IvrLogs />} />
          <Route path="booking-simulator" element={<BookingSimulator />} />
          <Route path="settings" element={<Settings />} />
          <Route path="profile" element={<Profile />} />
          <Route path="support" element={<Support />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
