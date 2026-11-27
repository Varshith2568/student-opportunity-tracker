import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { clearCurrentUser, getCurrentUser } from "../utils/auth";

export default function Navbar() {
    const user = getCurrentUser();
    const location = useLocation();
    const navigate = useNavigate();
    const [open, setOpen] = useState(false);
    const [dark, setDark] = useState(() => localStorage.getItem("sot-theme") === "dark");

    useEffect(() => {
        document.documentElement.dataset.theme = dark ? "dark" : "light";
        localStorage.setItem("sot-theme", dark ? "dark" : "light");
    }, [dark]);

    if (!user) {
        return null;
    }

    const logout = () => {
        clearCurrentUser();
        navigate("/");
    };

    const isActive = (path, exact) => {
        if (exact) {
            return location.pathname === path;
        }
        return location.pathname === path || location.pathname.startsWith(`${path}/`);
    };

    const links = user.role === "ADMIN"
        ? [
            { to: "/admin", label: "Dashboard", exact: true },
            { to: "/admin#catalog", label: "Manage Opportunities", exact: true },
            { to: "/admin/add", label: "Add Opportunity" }
        ]
        : [
            { to: "/dashboard", label: "Dashboard" },
            { to: "/opportunities", label: "Opportunities" },
            { to: "/bookmarks", label: "Bookmarks" },
            { to: "/applications", label: "Applications" },
            { to: "/ai-advisor", label: "AI Career Advisor" }
        ];

    return (
        <header className={`navbar ${open ? "open" : ""}`}>
            <div className="navbar-brand">
                <span className="brand-mark">sot.</span>
                <div>
                    <strong>Student Opportunity Tracker</strong>
                    <p>{user.role === "ADMIN" ? "Admin Console" : "Find internships, events, and more"}</p>
                </div>
            </div>

            <button
                type="button"
                className="theme-toggle"
                aria-label={dark ? "Switch to light appearance" : "Switch to dark appearance"}
                title={dark ? "Switch to light appearance" : "Switch to dark appearance"}
                onClick={() => setDark((value) => !value)}
            >
                {dark ? "☼" : "◐"}
            </button>
            <button
                type="button"
                className="nav-toggle"
                aria-label="Toggle navigation"
                onClick={() => setOpen((current) => !current)}
            >
                ☰
            </button>

            <nav>
                {links.map((link) => (
                    <Link
                        key={link.to + link.label}
                        to={link.to}
                        className={isActive(link.to.replace("#catalog", ""), link.exact) ? "active" : ""}
                        onClick={() => setOpen(false)}
                    >
                        {link.label}
                    </Link>
                ))}
            </nav>

            <div className="navbar-user">
                <div>
                    <strong>{user.role === "ADMIN" ? "Admin" : "Student"}</strong>
                    <p>{user.name}</p>
                </div>
                <button type="button" className="btn ghost" onClick={logout}>
                    Logout
                </button>
            </div>
        </header>
    );
}
