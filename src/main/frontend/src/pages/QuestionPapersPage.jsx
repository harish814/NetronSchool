import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { Plus, Search, Edit, Trash2, Eye, FileText, Copy, Download } from 'lucide-react';
import QuestionPaperModal from '../components/QuestionPaperModal';

const statusOptions = ['DRAFT', 'UNDER_REVIEW', 'APPROVED', 'PUBLISHED', 'ARCHIVED', 'EXPIRED'];
const typeOptions = ['EXAM', 'QUIZ', 'ASSIGNMENT', 'PRACTICE', 'MOCK_TEST', 'SURVEY', 'ENTRANCE'];

export default function QuestionPapersPage() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [typeFilter, setTypeFilter] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [selectedPaper, setSelectedPaper] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState('create');

  const { data, isLoading, error } = useQuery({
    queryKey: ['questionPapers', { search, statusFilter, typeFilter, page, size }],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search) params.append('searchText', search);
      if (statusFilter) params.append('statuses', statusFilter);
      if (typeFilter) params.append('type', typeFilter);
      params.append('page', page);
      params.append('size', size);
      params.append('sort', 'createdAt,desc');
      const response = await api.get(`/question-papers/search?${params.toString()}`);
      return response.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: (paper) => api.post('/question-papers', paper),
    onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['questionPapers'] }); setModalOpen(false); },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => api.put(`/question-papers/${id}`, data),
    onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['questionPapers'] }); setModalOpen(false); },
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => api.delete(`/question-papers/${id}`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['questionPapers'] }),
  });

  const cloneMutation = useMutation({
    mutationFn: (id) => api.post(`/question-papers/${id}/clone`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['questionPapers'] }),
  });

  const handleSubmit = (paperData) => {
    if (modalMode === 'create') createMutation.mutate(paperData);
    else if (selectedPaper) updateMutation.mutate({ id: selectedPaper.id, data: paperData });
  };

  const handleEdit = (paper) => { setSelectedPaper(paper); setModalMode('edit'); setModalOpen(true); };
  const handleDelete = (id) => { if (window.confirm('Delete this question paper?')) deleteMutation.mutate(id); };
  const handleView = (paper) => { setSelectedPaper(paper); setModalMode('view'); setModalOpen(true); };
  const handleClone = (id) => { cloneMutation.mutate(id); };
  const handleCreate = () => { setSelectedPaper(null); setModalMode('create'); setModalOpen(true); };

  if (isLoading) return <div className="flex items-center justify-center h-64"><div className="spinner" style={{ width: 40, height: 40 }} /></div>;
  if (error) return <div className="alert alert-error">Failed to load question papers.</div>;

  const papers = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const totalElements = data?.totalElements || 0;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Question Papers</h1>
          <p className="page-subtitle">Create and manage question papers for exams</p>
        </div>
        <button className="btn btn-primary" onClick={handleCreate}><Plus className="w-4 h-4" /> Create Paper</button>
      </div>

      <div className="card mb-6">
        <div className="card-body">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="relative flex-1"><Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400" /><input type="text" placeholder="Search by title..." value={search} onChange={(e) => setSearch(e.target.value)} className="form-input pl-10" /></div>
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} className="form-input w-full sm:w-40"><option value="">All Status</option>{statusOptions.map(s => <option key={s} value={s}>{s}</option>)}</select>
            <select value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)} className="form-input w-full sm:w-40"><option value="">All Types</option>{typeOptions.map(t => <option key={t} value={t}>{t}</option>)}</select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead><tr><th>Title</th><th>Subject</th><th>Type</th><th>Status</th><th>Duration</th><th>Total Marks</th><th>Created</th><th className="w-40">Actions</th></tr></thead>
            <tbody>
              {papers.length === 0 ? <tr><td colSpan={8} className="py-12 text-center text-slate-500">No question papers found</td></tr> : papers.map(paper => (
                <tr key={paper.id}>
                  <td className="font-medium max-w-xs truncate" title={paper.title}>{paper.title}</td>
                  <td>{paper.subject}</td>
                  <td><span className="badge badge-primary">{paper.type}</span></td>
                  <td><span className={`badge badge-${paper.status.toLowerCase() === 'published' ? 'success' : paper.status.toLowerCase() === 'draft' ? 'secondary' : 'warning'}`}>{paper.status}</span></td>
                  <td>{paper.durationMinutes} min</td>
                  <td>{paper.totalMarks}</td>
                  <td>{paper.createdAt ? new Date(paper.createdAt).toLocaleDateString() : '-'}</td>
                  <td>
                    <div className="flex items-center gap-1">
                      <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={() => handleView(paper)}><Eye className="w-4 h-4" /></button>
                      <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={() => handleEdit(paper)}><Edit className="w-4 h-4" /></button>
                      <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={() => handleClone(paper.id)} title="Clone"><Copy className="w-4 h-4" /></button>
                      <button className="p-1.5 rounded-lg hover:bg-slate-100 hover:text-red-600" onClick={() => handleDelete(paper.id)}><Trash2 className="w-4 h-4" /></button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="card-footer flex items-center justify-between">
            <p className="text-sm text-slate-500">Showing {page * size + 1} to {Math.min((page + 1) * size, totalElements)} of {totalElements} papers</p>
            <div className="flex gap-2">
              <button className="btn btn-secondary btn-sm" onClick={() => setPage(page - 1)} disabled={page === 0}>Previous</button>
              <button className="btn btn-secondary btn-sm" onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1}>Next</button>
            </div>
          </div>
        )}
      </div>

      {modalOpen && (
        <QuestionPaperModal
          paper={selectedPaper}
          mode={modalMode}
          onClose={() => setModalOpen(false)}
          onSubmit={handleSubmit}
          loading={createMutation.isPending || updateMutation.isPending}
        />
      )}
    </div>
  );
}
