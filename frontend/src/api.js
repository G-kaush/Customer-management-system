import axios from "axios";

const api = axios.create({
  baseURL: "/api",
  timeout: 120000
});

export const listCustomers = (page = 0, size = 20, search = "") =>
  api.get("/customers", { params: { page, size, search: search || undefined } });

export const getCustomer = (id) => api.get(`/customers/${id}`);

export const createCustomer = (payload) => api.post("/customers", payload);

export const updateCustomer = (id, payload) => api.put(`/customers/${id}`, payload);

export const startBulkUpload = (file) => {
  const formData = new FormData();
  formData.append("file", file);
  return api.post("/customers/bulk-upload", formData, {
    headers: { "Content-Type": "multipart/form-data" },
    timeout: 0
  });
};

export const getBulkStatus = (jobId) => api.get(`/customers/bulk-upload/${jobId}`);
