import React, { useEffect, useMemo, useState } from "react";
import {
  createCustomer,
  getBulkStatus,
  getCustomer,
  listCustomers,
  startBulkUpload,
  updateCustomer
} from "./api";

const emptyAddress = { addressLine1: "", addressLine2: "", city: "", country: "" };
const initialForm = {
  id: null,
  name: "",
  dateOfBirth: "",
  nicNumber: "",
  mobileNumbersText: "",
  familyMemberNicsText: "",
  addresses: [{ ...emptyAddress }]
};

function App() {
  const [form, setForm] = useState(initialForm);
  const [customers, setCustomers] = useState([]);
  const [totalPages, setTotalPages] = useState(0);
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState("");
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [bulkFile, setBulkFile] = useState(null);
  const [bulkStatus, setBulkStatus] = useState(null);

  const payload = useMemo(() => {
    const mobileNumbers = form.mobileNumbersText
      .split(",")
      .map((v) => v.trim())
      .filter(Boolean);

    const familyMemberNics = form.familyMemberNicsText
      .split(",")
      .map((v) => v.trim())
      .filter(Boolean);

    const addresses = form.addresses
      .filter((address) => address.addressLine1.trim() || address.city.trim() || address.country.trim())
      .map((address) => ({
        addressLine1: address.addressLine1.trim(),
        addressLine2: address.addressLine2.trim(),
        city: address.city.trim(),
        country: address.country.trim()
      }));

    return {
      name: form.name,
      dateOfBirth: form.dateOfBirth,
      nicNumber: form.nicNumber,
      mobileNumbers,
      familyMemberNics,
      addresses
    };
  }, [form]);

  useEffect(() => {
    fetchCustomers();
  }, [page]);

  useEffect(() => {
    if (!bulkStatus || !bulkStatus.id) {
      return undefined;
    }

    if (bulkStatus.status === "COMPLETED" || bulkStatus.status === "FAILED") {
      return undefined;
    }

    const interval = setInterval(async () => {
      try {
        const response = await getBulkStatus(bulkStatus.id);
        setBulkStatus(response.data);
        if (response.data.status === "COMPLETED") {
          setMessage("Bulk upload finished successfully.");
          fetchCustomers();
        }
      } catch (e) {
        setError(e.response?.data?.message || "Failed to poll bulk import status");
      }
    }, 2500);

    return () => clearInterval(interval);
  }, [bulkStatus]);

  const fetchCustomers = async (customSearch) => {
    setLoading(true);
    setError("");
    try {
      const response = await listCustomers(page, 20, customSearch !== undefined ? customSearch : search);
      setCustomers(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
    } catch (e) {
      setError(e.response?.data?.message || "Failed to fetch customers");
    } finally {
      setLoading(false);
    }
  };

  const handleAddressChange = (index, field, value) => {
    const next = [...form.addresses];
    next[index] = { ...next[index], [field]: value };
    setForm({ ...form, addresses: next });
  };

  const addAddress = () => {
    setForm({ ...form, addresses: [...form.addresses, { ...emptyAddress }] });
  };

  const removeAddress = (index) => {
    if (form.addresses.length === 1) {
      return;
    }
    setForm({ ...form, addresses: form.addresses.filter((_, i) => i !== index) });
  };

  const resetForm = () => {
    setForm(initialForm);
  };

  const editCustomer = async (id) => {
    setError("");
    setMessage("");
    try {
      const response = await getCustomer(id);
      const customer = response.data;
      setSelectedCustomer(customer);
      setForm({
        id: customer.id,
        name: customer.name,
        dateOfBirth: customer.dateOfBirth,
        nicNumber: customer.nicNumber,
        mobileNumbersText: (customer.mobileNumbers || []).join(", "),
        familyMemberNicsText: (customer.familyMemberNics || []).join(", "),
        addresses:
          (customer.addresses || []).map((address) => ({
            addressLine1: address.addressLine1 || "",
            addressLine2: address.addressLine2 || "",
            city: address.city || "",
            country: address.country || ""
          })) || [{ ...emptyAddress }]
      });
    } catch (e) {
      setError(e.response?.data?.message || "Failed to fetch customer detail");
    }
  };

  const submitCustomer = async (event) => {
    event.preventDefault();
    setMessage("");
    setError("");

    try {
      if (form.id) {
        await updateCustomer(form.id, payload);
        setMessage("Customer updated successfully.");
      } else {
        await createCustomer(payload);
        setMessage("Customer created successfully.");
      }
      resetForm();
      fetchCustomers();
    } catch (e) {
      setError(e.response?.data?.message || "Failed to save customer");
    }
  };

  const viewCustomer = async (id) => {
    setError("");
    setMessage("");
    try {
      const response = await getCustomer(id);
      setSelectedCustomer(response.data);
    } catch (e) {
      setError(e.response?.data?.message || "Failed to load customer");
    }
  };

  const submitBulkUpload = async () => {
    if (!bulkFile) {
      setError("Please choose an Excel file first.");
      return;
    }

    setError("");
    setMessage("");

    try {
      const response = await startBulkUpload(bulkFile);
      setBulkStatus({ id: response.data.jobId, status: response.data.status });
      setMessage("Bulk import started. Status will update automatically.");
    } catch (e) {
      setError(e.response?.data?.message || "Bulk upload failed to start");
    }
  };

  return (
    <div className="page-shell">
      <header className="hero">
        <h1>Customer Management Studio</h1>
        <p>Manage customers, relationships, addresses, and high-volume Excel imports.</p>
      </header>

      {(message || error) && (
        <div className={`flash ${error ? "error" : "success"}`}>{error || message}</div>
      )}

      <section className="grid-layout">
        <article className="card">
          <h2>{form.id ? "Update Customer" : "Create Customer"}</h2>
          <form onSubmit={submitCustomer} className="form-grid">
            <label>
              Name *
              <input
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </label>

            <label>
              Date of Birth *
              <input
                type="date"
                value={form.dateOfBirth}
                onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })}
                required
              />
            </label>

            <label>
              NIC Number *
              <input
                value={form.nicNumber}
                onChange={(e) => setForm({ ...form, nicNumber: e.target.value })}
                required
              />
            </label>

            <label>
              Mobile Numbers (comma separated)
              <input
                value={form.mobileNumbersText}
                onChange={(e) => setForm({ ...form, mobileNumbersText: e.target.value })}
              />
            </label>

            <label>
              Family Member NICs (comma separated)
              <input
                value={form.familyMemberNicsText}
                onChange={(e) => setForm({ ...form, familyMemberNicsText: e.target.value })}
              />
            </label>

            <div className="address-block">
              <div className="address-head">
                <h3>Addresses</h3>
                <button type="button" onClick={addAddress} className="ghost-btn">
                  + Add Address
                </button>
              </div>
              {form.addresses.map((address, index) => (
                <div className="address-row" key={index}>
                  <input
                    placeholder="Address Line 1"
                    value={address.addressLine1}
                    onChange={(e) => handleAddressChange(index, "addressLine1", e.target.value)}
                  />
                  <input
                    placeholder="Address Line 2"
                    value={address.addressLine2}
                    onChange={(e) => handleAddressChange(index, "addressLine2", e.target.value)}
                  />
                  <input
                    placeholder="City"
                    value={address.city}
                    onChange={(e) => handleAddressChange(index, "city", e.target.value)}
                  />
                  <input
                    placeholder="Country"
                    value={address.country}
                    onChange={(e) => handleAddressChange(index, "country", e.target.value)}
                  />
                  <button type="button" onClick={() => removeAddress(index)} className="danger-link">
                    remove
                  </button>
                </div>
              ))}
            </div>

            <div className="button-row">
              <button type="submit" className="primary-btn">
                {form.id ? "Update Customer" : "Create Customer"}
              </button>
              <button type="button" className="secondary-btn" onClick={resetForm}>
                Reset
              </button>
            </div>
          </form>
        </article>

        <article className="card">
          <h2>Bulk Excel Import</h2>
          <p className="hint">Required columns: Name, DateOfBirth, NICNumber</p>
          <input
            type="file"
            accept=".xlsx"
            onChange={(e) => setBulkFile(e.target.files?.[0] || null)}
          />
          <button className="primary-btn" type="button" onClick={submitBulkUpload}>
            Upload Excel
          </button>

          {bulkStatus && (
            <div className="status-box">
              <p><strong>Job:</strong> {bulkStatus.id}</p>
              <p><strong>Status:</strong> {bulkStatus.status}</p>
              {bulkStatus.totalRecords !== undefined && (
                <>
                  <p><strong>Total:</strong> {bulkStatus.totalRecords}</p>
                  <p><strong>Created:</strong> {bulkStatus.createdRecords}</p>
                  <p><strong>Updated:</strong> {bulkStatus.updatedRecords}</p>
                  <p><strong>Failed:</strong> {bulkStatus.failedRecords}</p>
                </>
              )}
              {bulkStatus.errorMessage && <p className="error-text">{bulkStatus.errorMessage}</p>}
            </div>
          )}
        </article>
      </section>

      <section className="card">
        <div className="table-top">
          <h2>Customers</h2>
          <div className="search-row">
            <input
              placeholder="Search by name or NIC"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button type="button" className="secondary-btn" onClick={() => { setPage(0); fetchCustomers(search); }}>
              Search
            </button>
          </div>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Date of Birth</th>
                <th>NIC</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {!loading && customers.length === 0 && (
                <tr>
                  <td colSpan="5">No customers found.</td>
                </tr>
              )}
              {customers.map((customer) => (
                <tr key={customer.id}>
                  <td>{customer.id}</td>
                  <td>{customer.name}</td>
                  <td>{customer.dateOfBirth}</td>
                  <td>{customer.nicNumber}</td>
                  <td>
                    <div className="action-cell">
                      <button className="tiny-btn" type="button" onClick={() => viewCustomer(customer.id)}>
                        View
                      </button>
                      <button className="tiny-btn" type="button" onClick={() => editCustomer(customer.id)}>
                        Edit
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="pager">
          <button
            type="button"
            className="secondary-btn"
            onClick={() => setPage(Math.max(0, page - 1))}
            disabled={page === 0}
          >
            Previous
          </button>
          <span>Page {page + 1} of {Math.max(1, totalPages)}</span>
          <button
            type="button"
            className="secondary-btn"
            onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
            disabled={totalPages === 0 || page >= totalPages - 1}
          >
            Next
          </button>
        </div>
      </section>

      {selectedCustomer && (
        <section className="card detail-card">
          <h2>Customer Detail</h2>
          <p><strong>Name:</strong> {selectedCustomer.name}</p>
          <p><strong>DOB:</strong> {selectedCustomer.dateOfBirth}</p>
          <p><strong>NIC:</strong> {selectedCustomer.nicNumber}</p>
          <p><strong>Mobiles:</strong> {(selectedCustomer.mobileNumbers || []).join(", ") || "-"}</p>
          <p><strong>Family NICs:</strong> {(selectedCustomer.familyMemberNics || []).join(", ") || "-"}</p>

          <h3>Addresses</h3>
          {(selectedCustomer.addresses || []).length === 0 && <p>No addresses</p>}
          {(selectedCustomer.addresses || []).map((address) => (
            <div key={address.id} className="address-view">
              <span>{address.addressLine1}</span>
              <span>{address.addressLine2}</span>
              <span>{address.city}</span>
              <span>{address.country}</span>
            </div>
          ))}
        </section>
      )}
    </div>
  );
}

export default App;
