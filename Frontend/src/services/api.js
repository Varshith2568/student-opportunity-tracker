import axios from "axios";

const API = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || "http://127.0.0.1:8081/api"
});


export const aiApi = {
    chat: (message, studentId) =>
        API.post("/ai/chat", { message, studentId })
};


export function getApiError(error, fallback) {
    if (!error.response) {
        return "Unable to reach the server. Please make sure the backend is running.";
    }
    return error.response.data?.message || fallback || "Something went wrong. Please try again.";
}

export const authApi = {
    login: (email, password) => API.post("/auth/login", { email, password }),
    getUser: (id) => API.get(`/users/${id}`)
};

export const opportunityApi = {
    list: (params) => API.get("/opportunities", { params }),
    getById: (id) => API.get(`/opportunities/${id}`),
    create: (payload) => API.post("/opportunities", payload),
    update: (id, payload) => API.put(`/opportunities/${id}`, payload),
    remove: (id) => API.delete(`/opportunities/${id}`),
    search: (keyword) => API.get("/opportunities/search", { params: { keyword } }),
    filter: (params) => API.get("/opportunities/filter", { params }),
    skills: () => API.get("/opportunities/skills")
};

export const bookmarkApi = {
    create: (userId, opportunityId) => API.post("/bookmarks", { userId, opportunityId }),
    listByUser: (userId) => API.get(`/bookmarks/user/${userId}`),
    remove: (id) => API.delete(`/bookmarks/${id}`),
    check: (userId, opportunityId) => API.get("/bookmarks/check", { params: { userId, opportunityId } })
};

export const applicationApi = {
    create: (userId, opportunityId, status) =>
        API.post("/applications", { userId, opportunityId, status }),
    listByUser: (userId) => API.get(`/applications/user/${userId}`),
    updateStatus: (id, status) => API.put(`/applications/${id}/status`, null, { params: { status } }),
    remove: (id) => API.delete(`/applications/${id}`),
    check: (userId, opportunityId) =>
        API.get("/applications/check", {
            params: { userId, opportunityId },
            validateStatus: (status) => (status >= 200 && status < 300) || status === 204
        })
};

export const dashboardApi = {
    get: (userId) => API.get(`/dashboard/${userId}`),
    admin: () => API.get("/dashboard/admin")
};

export default API;
