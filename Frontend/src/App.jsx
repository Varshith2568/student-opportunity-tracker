import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import ProtectedRoute from "./components/ProtectedRoute";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Opportunities from "./pages/Opportunities";
import OpportunityDetails from "./pages/OpportunityDetails";
import Bookmarks from "./pages/Bookmarks";
import Applications from "./pages/Applications";
import AdminDashboard from "./pages/AdminDashboard";
import OpportunityForm from "./pages/OpportunityForm";
import AICareerAdvisor from "./pages/AICareerAdvisor";
function App() {
    return (
        <>
            <Navbar />
            <Routes>
                <Route path="/" element={<Login />} />
                <Route
                    path="/dashboard"
                    element={
                        <ProtectedRoute role="STUDENT">
                            <Dashboard />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/opportunities"
                    element={
                        <ProtectedRoute role="STUDENT">
                            <Opportunities />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/opportunities/:id"
                    element={
                        <ProtectedRoute role="STUDENT">
                            <OpportunityDetails />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/bookmarks"
                    element={
                        <ProtectedRoute role="STUDENT">
                            <Bookmarks />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/applications"
                    element={
                        <ProtectedRoute role="STUDENT">
                            <Applications />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin"
                    element={
                        <ProtectedRoute role="ADMIN">
                            <AdminDashboard />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/add"
                    element={
                        <ProtectedRoute role="ADMIN">
                            <OpportunityForm />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/edit/:id"
                    element={
                        <ProtectedRoute role="ADMIN">
                            <OpportunityForm />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/ai-advisor"
                    element={
                        <ProtectedRoute role="STUDENT">
                            <AICareerAdvisor />
                        </ProtectedRoute>
                    }
                />
            </Routes>
        </>
    );
}

export default App;
