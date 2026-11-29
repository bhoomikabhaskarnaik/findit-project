import { Link, Navigate, Route, Routes, useLocation } from "react-router-dom";
import { useAuth } from "./auth.jsx";
import Navbar from "./components/Navbar.jsx";
import AuthPage from "./pages/AuthPage.jsx";
import Home from "./pages/Home.jsx";
import RegisterItem from "./pages/RegisterItem.jsx";
import MyItems from "./pages/MyItems.jsx";
import ScanQr from "./pages/ScanQr.jsx";
import ScanToken from "./pages/ScanToken.jsx";
import ReportFound from "./pages/ReportFound.jsx";
import ReportLost from "./pages/ReportLost.jsx";
import MyLost from "./pages/MyLost.jsx";
import Quiz from "./pages/Quiz.jsx";
import Notifications from "./pages/Notifications.jsx";

function Protected({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}

export default function App() {
  const { user } = useAuth();
  const location = useLocation();
  const isDashboard = location.pathname === "/";
  return (
    <>
      {!isDashboard && <Navbar />}
      <main className={isDashboard ? "dashboard-container" : "container"}>
        {!isDashboard && user && location.pathname !== "/login" && (
          <Link to="/" className="back-to-dashboard">← Back to Dashboard</Link>
        )}
        <Routes>
          <Route path="/login" element={<AuthPage />} />
          {/* public: a finder does not need an account to scan a QR */}
          <Route path="/scan" element={<ScanQr />} />
          <Route path="/scan/:token" element={<ScanToken />} />

          <Route path="/" element={<Protected><Home /></Protected>} />
          <Route path="/items" element={<Protected><MyItems /></Protected>} />
          <Route path="/items/new" element={<Protected><RegisterItem /></Protected>} />
          <Route path="/found/new" element={<Protected><ReportFound /></Protected>} />
          <Route path="/lost/new" element={<Protected><ReportLost /></Protected>} />
          <Route path="/lost" element={<Protected><MyLost /></Protected>} />
          <Route path="/verify/:lostId/:foundId" element={<Protected><Quiz /></Protected>} />
          <Route path="/notifications" element={<Protected><Notifications /></Protected>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
