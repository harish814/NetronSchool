import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { Plus, Search, Edit, Trash2, Eye, DollarSign, Receipt, Download } from 'lucide-react';

const invoiceStatusOptions = ['PENDING', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'CANCELLED', 'REFUNDED'];
const paymentModeOptions = ['CASH', 'CHEQUE', 'DEMAND_DRAFT', 'ONLINE', 'UPI', 'CARD', 'NET_BANKING', 'WALLET', 'BANK_TRANSFER', 'OTHER'];

export default function FeesPage() {
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState('invoices');
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);

  // Invoices
  const { data: invoicesData, isLoading: invoicesLoading } = useQuery({
    queryKey: ['feeInvoices', { search, statusFilter, page, size }],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search) params.append('search', search);
      if (statusFilter) params.append('status', statusFilter);
      params.append('page', page);
      params.append('size', size);
      params.append('sort', 'invoiceDate,desc');
      const response = await api.get(`/fee-invoices?${params.toString()}`);
      return response.data;
    },
  });

  // Payments
  const { data: paymentsData, isLoading: paymentsLoading } = useQuery({
    queryKey: ['feePayments', { search, page, size }],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search) params.append('search', search);
      params.append('page', page);
      params.append('size', size);
      params.append('sort', 'paymentDate,desc');
      const response = await api.get(`/fee-payments?${params.toString()}`);
      return response.data;
    },
  });

  // Collection Report
  const { data: collectionReport } = useQuery({
    queryKey: ['collectionReport'],
    queryFn: async () => {
      const response = await api.get('/fee-payments/collection-report', {
        params: { startDate: new Date(new Date().getFullYear(), 0, 1).toISOString().split('T')[0], endDate: new Date().toISOString().split('T')[0] }
      });
      return response.data;
    },
  });

  if (invoicesLoading && paymentsLoading) {
    return <div className="flex items-center justify-center h-64"><div className="spinner" style={{ width: 40, height: 40 }} /></div>;
  }

  const invoices = invoicesData?.content || [];
  const payments = paymentsData?.content || [];

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Fee Management</h1>
          <p className="page-subtitle">Manage fee invoices, payments, and collections</p>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="stats-grid mb-6">
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Total Collected</h3>
            <div className="p-2 rounded-lg bg-green-100 text-green-600"><DollarSign className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">₹{collectionReport?.totalCollected?.toLocaleString() || '0'}</p>
        </div>
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Transactions</h3>
            <div className="p-2 rounded-lg bg-blue-100 text-blue-600"><Receipt className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{collectionReport?.transactionCount || 0}</p>
        </div>
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Pending Invoices</h3>
            <div className="p-2 rounded-lg bg-orange-100 text-orange-600"><Eye className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{invoices.filter(i => i.status === 'PENDING' || i.status === 'PARTIALLY_PAID' || i.status === 'OVERDUE').length}</p>
        </div>
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Overdue</h3>
            <div className="p-2 rounded-lg bg-red-100 text-red-600"><DollarSign className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{invoices.filter(i => i.status === 'OVERDUE').length}</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="tabs mb-6">
        <button className={`tab ${activeTab === 'invoices' ? 'active' : ''}`} onClick={() => setActiveTab('invoices')}>Invoices</button>
        <button className={`tab ${activeTab === 'payments' ? 'active' : ''}`} onClick={() => setActiveTab('payments')}>Payments</button>
        <button className={`tab ${activeTab === 'concessions' ? 'active' : ''}`} onClick={() => setActiveTab('concessions')}>Concessions</button>
        <button className={`tab ${activeTab === 'structures' ? 'active' : ''}`} onClick={() => setActiveTab('structures')}>Fee Structures</button>
      </div>

      {activeTab === 'invoices' && (
        <InvoiceTab 
          invoices={invoices} 
          search={search} 
          setSearch={setSearch} 
          statusFilter={statusFilter} 
          setStatusFilter={setStatusFilter}
          page={page} 
          setPage={setPage}
          totalPages={invoicesData?.totalPages || 0}
          totalElements={invoicesData?.totalElements || 0}
        />
      )}

      {activeTab === 'payments' && (
        <PaymentTab 
          payments={payments} 
          search={search} 
          setSearch={setSearch}
          page={page} 
          setPage={setPage}
          totalPages={paymentsData?.totalPages || 0}
          totalElements={paymentsData?.totalElements || 0}
        />
      )}

      {activeTab === 'concessions' && <ConcessionsTab />}
      {activeTab === 'structures' && <StructuresTab />}
    </div>
  );
}

function InvoiceTab({ invoices, search, setSearch, statusFilter, setStatusFilter, page, setPage, totalPages, totalElements }) {
  return (
    <div>
      <div className="card mb-6">
        <div className="card-body">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="relative flex-1"><Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400" /><input type="text" placeholder="Search invoices..." value={search} onChange={(e) => setSearch(e.target.value)} className="form-input pl-10" /></div>
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} className="form-input w-full sm:w-40"><option value="">All Status</option>{invoiceStatusOptions.map(s => <option key={s} value={s}>{s}</option>)}</select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead><tr><th>Invoice #</th><th>Student</th><th>Class</th><th>Amount</th><th>Paid</th><th>Balance</th><th>Status</th><th>Due Date</th><th className="w-32">Actions</th></tr></thead>
            <tbody>
              {invoices.length === 0 ? <tr><td colSpan={9} className="py-12 text-center text-slate-500">No invoices found</td></tr> : invoices.map(inv => (
                <tr key={inv.id}>
                  <td className="font-medium">{inv.invoiceNumber}</td>
                  <td>{inv.student?.firstName} {inv.student?.lastName}</td>
                  <td>{inv.classEntity?.className || '-'}</td>
                  <td>₹{inv.totalAmount?.toLocaleString()}</td>
                  <td>₹{inv.paidAmount?.toLocaleString()}</td>
                  <td className="font-medium text-orange-600">₹{inv.balanceAmount?.toLocaleString()}</td>
                  <td><span className={`badge badge-${inv.status === 'PAID' ? 'success' : inv.status === 'OVERDUE' ? 'danger' : inv.status === 'PENDING' ? 'warning' : 'secondary'}`}>{inv.status}</span></td>
                  <td>{inv.dueDate ? new Date(inv.dueDate).toLocaleDateString() : '-'}</td>
                  <td>
                    <div className="flex items-center gap-1">
                      <button className="p-1.5 rounded-lg hover:bg-slate-100" title="View"><Eye className="w-4 h-4" /></button>
                      <button className="p-1.5 rounded-lg hover:bg-slate-100" title="Record Payment"><DollarSign className="w-4 h-4" /></button>
                      <button className="p-1.5 rounded-lg hover:bg-slate-100" title="Download Receipt"><Download className="w-4 h-4" /></button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {totalPages > 1 && <div className="card-footer flex items-center justify-between"><p className="text-sm text-slate-500">Showing {page * size + 1} to {Math.min((page + 1) * size, totalElements)} of {totalElements}</p><div className="flex gap-2"><button className="btn btn-secondary btn-sm" onClick={() => setPage(page - 1)} disabled={page === 0}>Previous</button><button className="btn btn-secondary btn-sm" onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1}>Next</button></div></div>}
      </div>
    </div>
  );
}

function PaymentTab({ payments, search, setSearch, page, setPage, totalPages, totalElements }) {
  return (
    <div>
      <div className="card mb-6"><div className="card-body"><div className="flex gap-4"><div className="relative flex-1"><Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400" /><input type="text" placeholder="Search payments..." value={search} onChange={(e) => setSearch(e.target.value)} className="form-input pl-10" /></div></div></div></div>
      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead><tr><th>Receipt #</th><th>Student</th><th>Invoice</th><th>Amount</th><th>Mode</th><th>Reference</th><th>Date</th><th>Status</th><th className="w-24">Actions</th></tr></thead>
            <tbody>
              {payments.length === 0 ? <tr><td colSpan={9} className="py-12 text-center text-slate-500">No payments found</td></tr> : payments.map(pay => (
                <tr key={pay.id}>
                  <td className="font-medium">{pay.receiptNumber}</td>
                  <td>{pay.student?.firstName} {pay.student?.lastName}</td>
                  <td>{pay.invoice?.invoiceNumber || '-'}</td>
                  <td>₹{pay.amount?.toLocaleString()}</td>
                  <td><span className="badge badge-primary">{pay.paymentMode}</span></td>
                  <td>{pay.transactionReference || '-'}</td>
                  <td>{pay.paymentDate ? new Date(pay.paymentDate).toLocaleDateString() : '-'}</td>
                  <td><span className={`badge badge-${pay.status === 'COMPLETED' ? 'success' : 'secondary'}`}>{pay.status}</span></td>
                  <td><div className="flex gap-1"><button className="p-1.5 rounded-lg hover:bg-slate-100" title="View Receipt"><Receipt className="w-4 h-4" /></button></div></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {totalPages > 1 && <div className="card-footer flex items-center justify-between"><p className="text-sm text-slate-500">Showing {page * size + 1} to {Math.min((page + 1) * size, totalElements)} of {totalElements}</p><div className="flex gap-2"><button className="btn btn-secondary btn-sm" onClick={() => setPage(page - 1)} disabled={page === 0}>Previous</button><button className="btn btn-secondary btn-sm" onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1}>Next</button></div></div>}
      </div>
    </div>
  );
}

function ConcessionsTab() {
  return <div className="card"><div className="card-body text-center py-12"><DollarSign className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Concessions Management</h3><p className="text-slate-500">Manage scholarships, discounts, and fee concessions</p></div></div>;
}

function StructuresTab() {
  return <div className="card"><div className="card-body text-center py-12"><DollarSign className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Fee Structures</h3><p className="text-slate-500">Define fee structures for different classes and academic years</p></div></div>;
}
